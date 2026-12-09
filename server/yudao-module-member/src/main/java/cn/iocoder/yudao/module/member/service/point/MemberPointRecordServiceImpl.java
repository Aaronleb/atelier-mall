package cn.iocoder.yudao.module.member.service.point;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.point.vo.recrod.MemberPointRecordPageReqVO;
import cn.iocoder.yudao.module.member.controller.app.point.vo.AppMemberPointRecordPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointDeficitLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointManualAdjustLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRecordDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.point.MemberPointDeficitLogMapper;
import cn.iocoder.yudao.module.member.dal.mysql.point.MemberPointManualAdjustLogMapper;
import cn.iocoder.yudao.module.member.dal.mysql.point.MemberPointRecordMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 积分记录 Service 实现类
 *
 * @author QingX
 */
@Slf4j
@Service
@Validated
public class MemberPointRecordServiceImpl implements MemberPointRecordService {

    @Resource
    private MemberPointRecordMapper memberPointRecordMapper;

    @Resource
    private MemberPointManualAdjustLogMapper manualAdjustLogMapper;

    @Resource
    private MemberPointDeficitLogMapper deficitLogMapper;

    @Resource
    private MemberPointBudgetService memberPointBudgetService;

    @Resource
    private MemberUserService memberUserService;

    @Resource
    private MemberUserMapper memberUserMapper;

    @Override
    public PageResult<MemberPointRecordDO> getPointRecordPage(MemberPointRecordPageReqVO pageReqVO) {
        // 根据用户昵称查询出用户 ids
        Set<Long> userIds = null;
        if (StringUtils.isNotBlank(pageReqVO.getNickname())) {
            List<MemberUserDO> users = memberUserService.getUserListByNickname(pageReqVO.getNickname());
            // 如果查询用户结果为空直接返回无需继续查询
            if (CollectionUtils.isEmpty(users)) {
                return PageResult.empty();
            }
            userIds = convertSet(users, MemberUserDO::getId);
        }
        // 执行查询
        return memberPointRecordMapper.selectPage(pageReqVO, userIds);
    }

    @Override
    public PageResult<MemberPointRecordDO> getPointRecordPage(Long userId, AppMemberPointRecordPageReqVO pageReqVO) {
        return memberPointRecordMapper.selectPage(userId, pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPointRecord(Long userId, Integer point, MemberPointBizTypeEnum bizType, String bizId) {
        if (point == 0) {
            return;
        }
        // 1. 校验用户积分余额
        MemberUserDO user = memberUserService.getUser(userId);
        Integer userPoint = ObjectUtil.defaultIfNull(user.getPoint(), 0);
        int totalPoint = userPoint + point; // 用户变动后的积分
        if (totalPoint < 0) {
            // 特殊：下单抵扣积分时，积分不足需抛出异常，使订单一起回滚。否则并发下单时，后一笔未扣积分却下单成功
            // 其它业务（例如说取消订单时，扣除已赠送的积分）保持原逻辑：积分不足时，打印日志后跳过
            if (bizType == MemberPointBizTypeEnum.ORDER_USE) {
                throw exception(USER_POINT_NOT_ENOUGH);
            }
            log.error("[createPointRecord][userId({}) point({}) bizType({}) bizId({}) {}]", userId, point, bizType, bizId,
                    USER_POINT_NOT_ENOUGH);
            return;
        }

        // 2. 更新用户积分
        boolean success = memberUserService.updateUserPoint(userId, point);
        if (!success) {
            throw exception(USER_POINT_NOT_ENOUGH);
        }
        totalPoint = memberUserService.getUser(userId).getPoint(); // 重新读取变动后的积分，避免并发时使用旧积分

        // 3. 增加积分记录
        MemberPointRecordDO record = new MemberPointRecordDO()
                .setUserId(userId).setBizId(bizId).setBizType(bizType.getType())
                .setTitle(bizType.getName()).setDescription(StrUtil.format(bizType.getDescription(), Math.abs(point)))
                .setPoint(point).setTotalPoint(totalPoint);
        memberPointRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createPointRecordIdempotent(Long userId, Integer point, MemberPointBizTypeEnum bizType, String bizId) {
        return createPointRecordIdempotent(userId, point, bizType, bizId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createPointRecordIdempotent(Long userId, Integer point, MemberPointBizTypeEnum bizType,
                                               String bizId, String customDescription) {
        if (point == null || point == 0) {
            return false;
        }
        String idempotentKey = buildIdempotentKey(userId, bizType.getType(), bizId);
        // 1. 幂等查重（唯一键 + 业务三元组双保险）
        if (memberPointRecordMapper.selectByIdempotentKey(idempotentKey) != null
                || memberPointRecordMapper.selectByUserIdAndBiz(userId, bizType.getType(), bizId) != null) {
            log.info("[createPointRecordIdempotent][重复事件幂等跳过] key={}", idempotentKey);
            return false;
        }

        // 2. 正向奖励类积分联动周期预算校验（退还用户自有抵扣积分不受营销预算拦截）
        if (point > 0 && isBudgetControlledBizType(bizType)) {
            boolean allowed = memberPointBudgetService.checkAndConsumeBudget(
                    point, bizType.getName() + ":" + bizId);
            if (!allowed) {
                log.warn("[createPointRecordIdempotent][预算超限拦截发放] userId={} point={} bizType={} bizId={}",
                        userId, point, bizType, bizId);
                return false;
            }
        }

        // 3. 校验余额
        MemberUserDO user = memberUserService.getUser(userId);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        int userPoint = ObjectUtil.defaultIfNull(user.getPoint(), 0);
        if (userPoint + point < 0) {
            if (bizType == MemberPointBizTypeEnum.ORDER_USE) {
                throw exception(USER_POINT_NOT_ENOUGH);
            }
            log.warn("[createPointRecordIdempotent][余额不足跳过] userId={} available={} delta={} bizType={} bizId={}",
                    userId, userPoint, point, bizType, bizId);
            return false;
        }

        // 4. 先写入带唯一索引的流水（若并发重复触发，由唯一索引兜底拦截），再更新余额
        int estimatedTotal = userPoint + point;
        String desc = StrUtil.isNotBlank(customDescription)
                ? customDescription
                : StrUtil.format(bizType.getDescription(), Math.abs(point));
        MemberPointRecordDO record = new MemberPointRecordDO()
                .setUserId(userId)
                .setBizId(bizId)
                .setBizType(bizType.getType())
                .setTitle(bizType.getName())
                .setDescription(desc)
                .setPoint(point)
                .setTotalPoint(estimatedTotal)
                .setIdempotentKey(idempotentKey);
        try {
            memberPointRecordMapper.insert(record);
        } catch (DuplicateKeyException ex) {
            log.info("[createPointRecordIdempotent][并发唯一索引幂等拦截] key={}", idempotentKey);
            return false;
        }

        boolean success = memberUserService.updateUserPoint(userId, point);
        if (!success) {
            throw exception(USER_POINT_NOT_ENOUGH);
        }
        Integer latestPoint = ObjectUtil.defaultIfNull(memberUserService.getUser(userId).getPoint(), 0);
        if (!Objects.equals(latestPoint, estimatedTotal)) {
            memberPointRecordMapper.updateById(new MemberPointRecordDO()
                    .setId(record.getId())
                    .setTotalPoint(latestPoint));
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deductPointWithDeficitIdempotent(Long userId, Integer expectedDeductPoint,
                                                MemberPointBizTypeEnum bizType, String bizId,
                                                Long orderId, Long afterSaleId, String remark) {
        if (expectedDeductPoint == null || expectedDeductPoint <= 0) {
            return 0;
        }
        String idempotentKey = buildIdempotentKey(userId, bizType.getType(), bizId);
        // 幂等检查：若流水表或差额表已存在该幂等键，说明本次冲正已执行过
        if (memberPointRecordMapper.selectByIdempotentKey(idempotentKey) != null
                || deficitLogMapper.selectByIdempotentKey(idempotentKey) != null) {
            log.info("[deductPointWithDeficitIdempotent][重复退款冲正幂等跳过] key={}", idempotentKey);
            return 0;
        }

        MemberUserDO user = memberUserService.getUser(userId);
        if (user == null) {
            return 0;
        }
        int available = Math.max(0, ObjectUtil.defaultIfNull(user.getPoint(), 0));
        int actualDeduct = Math.min(available, expectedDeductPoint);
        int deficit = expectedDeductPoint - actualDeduct;

        if (actualDeduct > 0) {
            String desc = deficit > 0
                    ? StrUtil.format("{}（应扣 {}，实扣 {}，差额 {} 已记入待补扣台账）",
                    StrUtil.blankToDefault(remark, bizType.getName()), expectedDeductPoint, actualDeduct, deficit)
                    : StrUtil.format(bizType.getDescription(), actualDeduct);
            MemberPointRecordDO record = new MemberPointRecordDO()
                    .setUserId(userId)
                    .setBizId(bizId)
                    .setBizType(bizType.getType())
                    .setTitle(bizType.getName())
                    .setDescription(desc)
                    .setPoint(-actualDeduct)
                    .setTotalPoint(available - actualDeduct)
                    .setIdempotentKey(idempotentKey);
            try {
                memberPointRecordMapper.insert(record);
            } catch (DuplicateKeyException ex) {
                log.info("[deductPointWithDeficitIdempotent][并发唯一索引幂等拦截] key={}", idempotentKey);
                return 0;
            }
            boolean updated = memberUserService.updateUserPoint(userId, -actualDeduct);
            if (!updated) {
                throw exception(USER_POINT_NOT_ENOUGH);
            }
            Integer latestPoint = ObjectUtil.defaultIfNull(memberUserService.getUser(userId).getPoint(), 0);
            if (!Objects.equals(latestPoint, available - actualDeduct)) {
                memberPointRecordMapper.updateById(new MemberPointRecordDO()
                        .setId(record.getId())
                        .setTotalPoint(latestPoint));
            }
        }

        if (deficit > 0) {
            MemberPointDeficitLogDO deficitLog = MemberPointDeficitLogDO.builder()
                    .userId(userId)
                    .orderId(orderId)
                    .afterSaleId(afterSaleId)
                    .bizType(bizType.getType())
                    .idempotentKey(idempotentKey)
                    .expectedDeductPoint(expectedDeductPoint)
                    .actualDeductPoint(actualDeduct)
                    .deficitPoint(deficit)
                    .status(MemberPointDeficitLogDO.STATUS_PENDING)
                    .remark(StrUtil.blankToDefault(remark, "退款扣回积分余额不足，已扣至0并记录待补扣差额"))
                    .build();
            try {
                deficitLogMapper.insert(deficitLog);
            } catch (DuplicateKeyException ex) {
                log.info("[deductPointWithDeficitIdempotent][差额记录并发幂等拦截] key={}", idempotentKey);
            }
        }
        return actualDeduct;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberPointManualAdjustLogDO manualAdjustPoint(Long userId, Integer adjustPoint, String reason,
                                                          String voucherDesc, Long operatorId, String operatorName) {
        // 1. 强校验必填原因与非零变动值
        if (StrUtil.isBlank(reason)) {
            throw exception(POINT_MANUAL_ADJUST_REASON_REQUIRED);
        }
        if (adjustPoint == null || adjustPoint == 0) {
            throw exception(POINT_MANUAL_ADJUST_REASON_REQUIRED);
        }
        MemberUserDO user = memberUserService.getUser(userId);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        int beforePoint = ObjectUtil.defaultIfNull(user.getPoint(), 0);
        // 2. 扣减不得超过会员当前可用余额
        if (adjustPoint < 0 && beforePoint < Math.abs(adjustPoint)) {
            throw exception(POINT_MANUAL_DEDUCT_INSUFFICIENT);
        }

        // 3. 更新余额并写入不可篡改的新流水
        boolean updated = memberUserService.updateUserPoint(userId, adjustPoint);
        if (!updated) {
            throw exception(POINT_MANUAL_DEDUCT_INSUFFICIENT);
        }
        int afterPoint = ObjectUtil.defaultIfNull(memberUserService.getUser(userId).getPoint(), 0);
        MemberPointBizTypeEnum bizType = adjustPoint > 0
                ? MemberPointBizTypeEnum.ADMIN
                : MemberPointBizTypeEnum.ADMIN_MANUAL_DEDUCT;
        String bizId = "manual:" + System.currentTimeMillis() + ":" + UUID.randomUUID().toString().substring(0, 8);
        String desc = StrUtil.format("人工调整({}积分)，原因：{}{}",
                adjustPoint > 0 ? "+" + adjustPoint : adjustPoint,
                reason.trim(),
                StrUtil.isNotBlank(voucherDesc) ? "，凭证：" + voucherDesc.trim() : "");
        MemberPointRecordDO record = new MemberPointRecordDO()
                .setUserId(userId)
                .setBizId(bizId)
                .setBizType(bizType.getType())
                .setTitle(bizType.getName())
                .setDescription(desc)
                .setPoint(adjustPoint)
                .setTotalPoint(afterPoint)
                .setIdempotentKey(buildIdempotentKey(userId, bizType.getType(), bizId));
        memberPointRecordMapper.insert(record);

        // 4. 写入人工调整审计日志
        MemberPointManualAdjustLogDO adjustLog = MemberPointManualAdjustLogDO.builder()
                .userId(userId)
                .adjustPoint(adjustPoint)
                .beforePoint(beforePoint)
                .afterPoint(afterPoint)
                .reason(reason.trim())
                .voucherDesc(StrUtil.trimToEmpty(voucherDesc))
                .operatorId(operatorId)
                .operatorName(StrUtil.blankToDefault(operatorName, String.valueOf(operatorId)))
                .pointRecordId(record.getId())
                .status(1)
                .build();
        manualAdjustLogMapper.insert(adjustLog);
        return adjustLog;
    }

    @Override
    public PageResult<MemberPointManualAdjustLogDO> getManualAdjustLogPage(PageParam pageParam, Long userId, Long operatorId) {
        return manualAdjustLogMapper.selectPage(pageParam, userId, operatorId);
    }

    @Override
    public PageResult<MemberPointDeficitLogDO> getDeficitLogPage(PageParam pageParam, Long userId, Long orderId, Integer status) {
        return deficitLogMapper.selectPage(pageParam, userId, orderId, status);
    }

    @Override
    public Map<String, Object> reconcilePoints(Long userId) {
        List<MemberUserDO> users;
        if (userId != null) {
            MemberUserDO single = memberUserMapper.selectById(userId);
            users = single != null ? Collections.singletonList(single) : Collections.emptyList();
        } else {
            users = memberUserMapper.selectList();
        }

        List<Map<String, Object>> sumRows = memberPointRecordMapper.selectSumPointGroupByUser(userId);
        Map<Long, Integer> recordSumMap = new HashMap<>();
        for (Map<String, Object> row : sumRows) {
            Object uidObj = row.get("userId");
            if (uidObj == null) {
                uidObj = row.get("userid");
            }
            Object sumObj = row.get("sumPoint");
            if (sumObj == null) {
                sumObj = row.get("sumpoint");
            }
            if (uidObj instanceof Number && sumObj instanceof Number) {
                recordSumMap.put(((Number) uidObj).longValue(), ((Number) sumObj).intValue());
            }
        }

        List<Map<String, Object>> diffList = new ArrayList<>();
        long totalUserPoint = 0L;
        long totalRecordPoint = 0L;
        for (MemberUserDO user : users) {
            int accountPoint = ObjectUtil.defaultIfNull(user.getPoint(), 0);
            int sumPoint = recordSumMap.getOrDefault(user.getId(), 0);
            totalUserPoint += accountPoint;
            totalRecordPoint += sumPoint;
            if (accountPoint != sumPoint) {
                Map<String, Object> diff = new LinkedHashMap<>();
                diff.put("userId", user.getId());
                diff.put("nickname", user.getNickname());
                diff.put("userPoint", accountPoint);
                diff.put("recordSumPoint", sumPoint);
                diff.put("diffPoint", accountPoint - sumPoint);
                diffList.add(diff);
            }
        }

        List<MemberPointDeficitLogDO> pendingDeficits = deficitLogMapper.selectPendingList(userId);
        int deficitTotalPoint = pendingDeficits.stream()
                .mapToInt(d -> ObjectUtil.defaultIfNull(d.getDeficitPoint(), 0))
                .sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("checkedUserCount", users.size());
        result.put("diffUserCount", diffList.size());
        result.put("balanced", diffList.isEmpty());
        result.put("totalUserPoint", totalUserPoint);
        result.put("totalRecordPoint", totalRecordPoint);
        result.put("diffList", diffList);
        result.put("pendingDeficitCount", pendingDeficits.size());
        result.put("pendingDeficitTotalPoint", deficitTotalPoint);
        result.put("reconcileTime", LocalDateTime.now().toString());
        return result;
    }

    /**
     * 构造全局规范幂等键，保证长度不超过 120 字符
     */
    private String buildIdempotentKey(Long userId, Integer bizType, String bizId) {
        String raw = "u:" + userId + ":t:" + bizType + ":b:" + StrUtil.nullToEmpty(bizId);
        if (raw.length() <= 120) {
            return raw;
        }
        return "u:" + userId + ":t:" + bizType + ":h:" + DigestUtil.md5Hex(raw);
    }

    /**
     * 仅奖励发放类积分计入营销预算，退款退还用户自有抵扣积分与管理员人工调整不计入发放预算拦截
     */
    private boolean isBudgetControlledBizType(MemberPointBizTypeEnum bizType) {
        return bizType == MemberPointBizTypeEnum.SIGN
                || bizType == MemberPointBizTypeEnum.ORDER_GIVE
                || bizType == MemberPointBizTypeEnum.GIFT_GIVE
                || bizType == MemberPointBizTypeEnum.REFERRAL_FIRST_ORDER
                || bizType == MemberPointBizTypeEnum.TASK_REWARD;
    }

}
