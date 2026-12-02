package cn.iocoder.yudao.module.trade.service.task;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.api.address.MemberAddressApi;
import cn.iocoder.yudao.module.member.api.profile.MemberProfileApi;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.promotion.api.coupon.CouponApi;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.task.vo.TradeTaskRecordPageReqVO;
import cn.iocoder.yudao.module.trade.controller.app.task.vo.AppTradeTaskRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskConfigDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.task.TradeTaskRecordDO;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.task.TradeTaskConfigMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.task.TradeTaskRecordMapper;
import cn.iocoder.yudao.module.trade.enums.order.TradeOrderStatusEnum;
import cn.iocoder.yudao.module.trade.enums.task.TradeTaskTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

/**
 * 任务奖励 Service 实现类
 */
@Service
@Validated
@Slf4j
public class TradeTaskServiceImpl implements TradeTaskService {

    private static final Integer TASK_STATUS_UNFINISHED = 1;
    private static final Integer TASK_STATUS_CLAIMABLE = 2;
    private static final Integer TASK_STATUS_CLAIMED = 3;

    @Resource
    private TradeTaskConfigMapper tradeTaskConfigMapper;
    @Resource
    private TradeTaskRecordMapper tradeTaskRecordMapper;
    @Resource
    private TradeOrderMapper tradeOrderMapper;
    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private MemberProfileApi memberProfileApi;
    @Resource
    private MemberAddressApi memberAddressApi;
    @Resource
    private CouponApi couponApi;
    @Resource
    private cn.iocoder.yudao.module.member.api.point.MemberPointApi memberPointApi;

    @Override
    public List<AppTradeTaskRespVO> getTaskList(Long userId) {
        List<TradeTaskConfigDO> configs = tradeTaskConfigMapper.selectEnabledList();
        if (configs.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, TradeTaskRecordDO> recordMap = new HashMap<>();
        for (TradeTaskRecordDO record : tradeTaskRecordMapper.selectListByUserId(userId)) {
            recordMap.put(record.getTaskId(), record);
        }
        List<AppTradeTaskRespVO> result = new ArrayList<>();
        for (TradeTaskConfigDO config : configs) {
            AppTradeTaskRespVO resp = new AppTradeTaskRespVO();
            resp.setId(config.getId());
            resp.setType(config.getType());
            resp.setName(config.getName());
            resp.setDescription(config.getDescription());
            resp.setWeight(config.getWeight());
            resp.setRewardPoint(config.getRewardPoint());
            resp.setRewardCouponCount(countCouponTemplateIds(config.getRewardCouponTemplateIds()));
            TradeTaskRecordDO record = recordMap.get(config.getId());
            if (record != null) {
                resp.setStatus(TASK_STATUS_CLAIMED);
                resp.setClaimTime(record.getClaimTime());
            } else if (isConditionMet(config, userId)) {
                resp.setStatus(TASK_STATUS_CLAIMABLE);
            } else {
                resp.setStatus(TASK_STATUS_UNFINISHED);
            }
            result.add(resp);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimTask(Long userId, Long taskId) {
        TradeTaskConfigDO config = tradeTaskConfigMapper.selectById(taskId);
        if (config == null || !Integer.valueOf(0).equals(config.getStatus())) {
            throw exception0(400, "任务不存在或已停用");
        }
        // 防重复领取
        if (tradeTaskRecordMapper.selectByUserIdAndTaskId(userId, taskId) != null) {
            throw exception0(400, "该任务奖励已领取");
        }
        // 校验资格
        if (!isConditionMet(config, userId)) {
            throw exception0(400, "任务条件尚未完成，暂时无法领取");
        }
        // 1. 发放优惠券
        List<Long> couponIds = Collections.emptyList();
        Map<Long, Integer> giveCoupons = parseCouponTemplates(config.getRewardCouponTemplateIds());
        if (!giveCoupons.isEmpty()) {
            couponIds = couponApi.takeCouponsByAdmin(giveCoupons, userId);
        }
        // 2. 发放积分
        int point = config.getRewardPoint() != null ? config.getRewardPoint() : 0;
        if (point > 0) {
            memberPointApi.addPoint(userId, point, MemberPointBizTypeEnum.ADMIN.getType(), "task-" + taskId);
        }
        // 3. 记录
        tradeTaskRecordMapper.insert(TradeTaskRecordDO.builder()
                .userId(userId).taskId(taskId).taskType(config.getType())
                .rewardCouponIds(StrUtil.join(",", couponIds)).rewardPoint(point)
                .claimTime(LocalDateTime.now()).build());
    }

    // ========== 管理后台 ==========

    @Override
    public PageResult<TradeTaskConfigDO> getConfigPage(TradeTaskPageReqVO reqVO) {
        return tradeTaskConfigMapper.selectPage(reqVO);
    }

    @Override
    public List<TradeTaskConfigDO> getConfigList() {
        return tradeTaskConfigMapper.selectEnabledList();
    }

    @Override
    public Long createConfig(TradeTaskConfigSaveReqVO reqVO) {
        validateConfigType(reqVO.getType());
        TradeTaskConfigDO config = buildConfig(reqVO);
        tradeTaskConfigMapper.insert(config);
        return config.getId();
    }

    @Override
    public void updateConfig(TradeTaskConfigSaveReqVO reqVO) {
        if (reqVO.getId() == null || tradeTaskConfigMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "任务配置不存在");
        }
        validateConfigType(reqVO.getType());
        TradeTaskConfigDO config = buildConfig(reqVO);
        config.setId(reqVO.getId());
        tradeTaskConfigMapper.updateById(config);
    }

    @Override
    public void deleteConfig(Long id) {
        tradeTaskConfigMapper.deleteById(id);
    }

    @Override
    public PageResult<TradeTaskRecordDO> getRecordPage(TradeTaskRecordPageReqVO reqVO) {
        return tradeTaskRecordMapper.selectPage(reqVO);
    }

    // ========== 条件判断 ==========

    /**
     * 判断用户是否满足任务条件
     */
    private boolean isConditionMet(TradeTaskConfigDO config, Long userId) {
        int value = config.getConditionValue() != null ? config.getConditionValue() : defaultConditionValue(config.getType());
        TradeTaskTypeEnum type = valueOfTaskType(config.getType());
        if (type == null) {
            return false;
        }
        switch (type) {
            case NEW_MEMBER: {
                MemberUserRespDTO user = memberUserApi.getUser(userId);
                return user != null && user.getCreateTime() != null
                        && user.getCreateTime().plusDays(value).isAfter(LocalDateTime.now());
            }
            case PROFILE: {
                MemberUserRespDTO user = memberUserApi.getUser(userId);
                if (user == null) {
                    return false;
                }
                int finished = 0;
                if (StrUtil.isNotBlank(user.getNickname())) {
                    finished++;
                }
                if (StrUtil.isNotBlank(user.getAvatar())) {
                    finished++;
                }
                if (StrUtil.isNotBlank(user.getMobile())) {
                    finished++;
                }
                if (memberAddressApi.getDefaultAddress(userId) != null) {
                    finished++;
                }
                return finished >= value;
            }
            case PROFILE_QUESTION: {
                return memberProfileApi.getAnsweredQuestionCount(userId) >= value;
            }
            case FIRST_ORDER:
            case REPURCHASE: {
                Long orderCount = tradeOrderMapper.selectCount(new LambdaQueryWrapperX<TradeOrderDO>()
                        .eq(TradeOrderDO::getUserId, userId)
                        .eq(TradeOrderDO::getPayStatus, true)
                        .ne(TradeOrderDO::getStatus, TradeOrderStatusEnum.CANCELED.getStatus()));
                return orderCount != null && orderCount >= value;
            }
            default:
                return false;
        }
    }

    private int defaultConditionValue(Integer type) {
        if (Integer.valueOf(TradeTaskTypeEnum.NEW_MEMBER.getType()).equals(type)) {
            return 7;
        }
        if (Integer.valueOf(TradeTaskTypeEnum.PROFILE.getType()).equals(type)) {
            return 3;
        }
        if (Integer.valueOf(TradeTaskTypeEnum.FIRST_ORDER.getType()).equals(type)) {
            return 1;
        }
        if (Integer.valueOf(TradeTaskTypeEnum.REPURCHASE.getType()).equals(type)) {
            return 2;
        }
        if (Integer.valueOf(TradeTaskTypeEnum.PROFILE_QUESTION.getType()).equals(type)) {
            return 2;
        }
        return 0;
    }

    private TradeTaskTypeEnum valueOfTaskType(Integer type) {
        for (TradeTaskTypeEnum value : TradeTaskTypeEnum.values()) {
            if (Objects.equals(value.getType(), type)) {
                return value;
            }
        }
        return null;
    }

    private void validateConfigType(Integer type) {
        if (valueOfTaskType(type) == null) {
            throw exception0(400, "任务类型不正确");
        }
    }

    private TradeTaskConfigDO buildConfig(TradeTaskConfigSaveReqVO reqVO) {
        return TradeTaskConfigDO.builder()
                .type(reqVO.getType()).name(reqVO.getName()).description(reqVO.getDescription())
                .weight(reqVO.getWeight() != null ? reqVO.getWeight() : 0)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : 0)
                .conditionValue(reqVO.getConditionValue())
                .rewardCouponTemplateIds(StrUtil.join(",", reqVO.getRewardCouponTemplateIds() == null
                        ? Collections.emptyList() : reqVO.getRewardCouponTemplateIds()))
                .rewardPoint(reqVO.getRewardPoint() != null ? reqVO.getRewardPoint() : 0)
                .build();
    }

    private Map<Long, Integer> parseCouponTemplates(String templateIds) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        if (StrUtil.isBlank(templateIds)) {
            return result;
        }
        for (String id : templateIds.split(",")) {
            if (StrUtil.isNotBlank(id)) {
                result.put(Long.valueOf(id.trim()), 1);
            }
        }
        return result;
    }

    private int countCouponTemplateIds(String templateIds) {
        return parseCouponTemplates(templateIds).size();
    }

}
