package cn.iocoder.yudao.module.trade.service.gift;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftManualActionReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftClaimReqVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftInfoRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftRoleDetailRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftShareRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.gift.TradeGiftAuditLogDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.gift.TradeGiftRecordDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import cn.iocoder.yudao.module.trade.dal.mysql.gift.TradeGiftAuditLogMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.gift.TradeGiftRecordMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderItemMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderMapper;
import cn.iocoder.yudao.module.trade.enums.order.TradeOrderRefundStatusEnum;
import cn.iocoder.yudao.module.trade.enums.order.TradeOrderStatusEnum;
import cn.iocoder.yudao.module.trade.framework.delivery.core.client.dto.ExpressTrackRespDTO;
import cn.iocoder.yudao.module.trade.service.order.TradeOrderQueryService;
import cn.iocoder.yudao.module.trade.service.order.TradeOrderUpdateService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.getFirst;
import static cn.iocoder.yudao.module.trade.enums.ErrorCodeConstants.*;

/**
 * 礼赠 Service 实现类（V2 · FR-060 ~ FR-063）
 * <p>
 * 核心保障：
 * 1. 付款会员（payerUserId）与收礼会员（receiverUserId）在 trade_gift_record 中显式隔离；
 * 2. 仅已支付订单可分享/领取，分享链接单笔唯一绑定，响应严格脱敏；
 * 3. 收礼领取与超时取消通过数据库原子条件更新（WHERE id=? AND gift_status='UNCLAIMED' AND version=?）严格互斥；
 * 4. 礼赠积分严格读取 Wave 0 规则 oq011.gift.policy，未冻结或 PENDING_CONFIRM 时绝不擅自发放，退款时幂等扣回。
 */
@Service
@Validated
@Slf4j
public class TradeGiftServiceImpl implements TradeGiftService {

    private static final String RULE_KEY_GIFT_POLICY = "oq011.gift.policy";
    private static final int DEFAULT_EXPIRE_HOURS = 72;

    private static final Integer LEGACY_CLAIM_WAIT = 0;
    private static final Integer LEGACY_CLAIM_CLAIMED = 1;
    private static final Integer LEGACY_CLAIM_EXPIRED = 3;

    private static final String ROLE_PAYER = "PAYER";
    private static final String ROLE_RECEIVER = "RECEIVER";
    private static final String POINT_OWNER_PAYER = "PAYER";
    private static final String POINT_OWNER_RECEIVER = "RECEIVER";
    private static final String POINT_OWNER_BOTH = "BOTH";
    private static final String POINT_OWNER_PENDING = "PENDING_CONFIRM";

    /**
     * 兜底超时天数（当规则未配置 expireHours 时生效）
     */
    @Value("${yudao.trade.gift.claim-timeout-days:3}")
    private Integer claimTimeoutDays;

    @Resource
    @Lazy // 避免与 TradeOrderUpdateService -> TradeGiftOrderHandler -> TradeGiftService 形成循环依赖
    private TradeOrderUpdateService tradeOrderUpdateService;
    @Resource
    private TradeOrderQueryService tradeOrderQueryService;
    @Resource
    private TradeOrderMapper tradeOrderMapper;
    @Resource
    private TradeOrderItemMapper tradeOrderItemMapper;
    @Resource
    private TradeGiftRecordMapper tradeGiftRecordMapper;
    @Resource
    private TradeGiftAuditLogMapper tradeGiftAuditLogMapper;
    @Resource
    private MallRuleConfigService mallRuleConfigService;
    @Resource
    private MemberPointApi memberPointApi;
    @Resource
    private MemberUserApi memberUserApi;

    @Override
    public AppTradeGiftInfoRespVO getGiftInfo(String token) {
        TradeOrderDO order = validateGiftOrderByToken(token);
        TradeGiftRecordDO record = ensureGiftRecord(order);
        GiftPolicy policy = loadGiftPolicy();

        AppTradeGiftInfoRespVO resp = new AppTradeGiftInfoRespVO();
        resp.setGiftStatus(record.getGiftStatus());
        resp.setStatus(mapLegacyStatus(record.getGiftStatus(), order));
        resp.setGiftMessage(StrUtil.blankToDefault(record.getGiftMessage(), order.getGiftMessage()));
        resp.setPayTime(order.getPayTime());
        resp.setExpireTime(record.getExpireTime());
        resp.setBuyerName(resolvePayerDisplayName(record.getPayerUserId()));
        resp.setReceiverName(maskName(StrUtil.blankToDefault(record.getReceiverName(), order.getReceiverName())));
        resp.setShowPrice(policy.showPriceToReceiver);
        // 隐私隔离：仅当规则明确允许向收礼人展示价格时才返回 payPrice
        resp.setPayPrice(policy.showPriceToReceiver ? order.getPayPrice() : null);
        resp.setRequireAdultTip(policy.requireAdultTip);

        boolean claimable = isRecordClaimable(order, record);
        resp.setClaimable(claimable);
        if (!claimable) {
            resp.setUnavailableReason(resolveUnavailableReason(order, record));
        }

        TradeOrderItemDO item = getFirst(tradeOrderItemMapper.selectListByOrderId(order.getId()));
        if (item != null) {
            resp.setSpuName(item.getSpuName());
            resp.setPicUrl(item.getPicUrl());
            resp.setCount(item.getCount());
        }
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimGift(AppTradeGiftClaimReqVO reqVO, Long loginUserId) {
        TradeOrderDO order = validateGiftOrderByToken(reqVO.getToken());
        if (!Boolean.TRUE.equals(order.getPayStatus())) {
            throw exception(GIFT_ORDER_NOT_PAID);
        }
        TradeGiftRecordDO record = ensureGiftRecord(order);

        // 1. 业务状态预检，给出精确错误码
        if (TradeGiftStatusEnum.UNPAID.getCode().equals(record.getGiftStatus())) {
            throw exception(GIFT_ORDER_NOT_PAID);
        }
        if (TradeGiftStatusEnum.CLAIMED.getCode().equals(record.getGiftStatus())) {
            throw exception(GIFT_ALREADY_CLAIMED);
        }
        if (isTerminalInvalidStatus(record.getGiftStatus()) || isExpired(record)) {
            throw exception(GIFT_EXPIRED_OR_CANCELED);
        }
        if (TradeOrderStatusEnum.isCanceled(order.getStatus())
                || !isRefundNone(order.getRefundStatus())) {
            throw exception(GIFT_EXPIRED_OR_CANCELED);
        }

        // 2. 数据库原子条件更新（WHERE id=? AND gift_status='UNCLAIMED' AND version=?）
        //    确保与超时取消 Job 并发竞争时只有一个终态胜出
        LocalDateTime now = LocalDateTime.now();
        TradeGiftRecordDO recordUpdate = new TradeGiftRecordDO()
                .setGiftStatus(TradeGiftStatusEnum.CLAIMED.getCode())
                .setReceiverUserId(loginUserId)
                .setClaimTime(now)
                .setReceiverName(reqVO.getReceiverName())
                .setReceiverMobile(reqVO.getReceiverMobile())
                .setReceiverAreaId(reqVO.getReceiverAreaId())
                .setReceiverDetailAddress(reqVO.getReceiverDetailAddress());
        int updated = tradeGiftRecordMapper.updateByIdAndStatusAndVersion(
                record.getId(), TradeGiftStatusEnum.UNCLAIMED.getCode(), record.getVersion(), recordUpdate);
        if (updated == 0) {
            TradeGiftRecordDO latest = tradeGiftRecordMapper.selectById(record.getId());
            if (latest != null && TradeGiftStatusEnum.CLAIMED.getCode().equals(latest.getGiftStatus())) {
                throw exception(GIFT_ALREADY_CLAIMED);
            }
            if (latest != null && isTerminalInvalidStatus(latest.getGiftStatus())) {
                throw exception(GIFT_EXPIRED_OR_CANCELED);
            }
            throw exception(GIFT_CONCURRENT_CONFLICT);
        }

        // 3. 同步原子更新 trade_order，防止与订单取消/超时并发覆盖
        TradeOrderDO orderUpdate = new TradeOrderDO()
                .setReceiverName(reqVO.getReceiverName())
                .setReceiverMobile(reqVO.getReceiverMobile())
                .setReceiverAreaId(reqVO.getReceiverAreaId())
                .setReceiverDetailAddress(reqVO.getReceiverDetailAddress())
                .setGiftClaimStatus(LEGACY_CLAIM_CLAIMED)
                .setGiftClaimTime(now);
        int orderUpdated = tradeOrderMapper.update(orderUpdate, new LambdaUpdateWrapper<TradeOrderDO>()
                .eq(TradeOrderDO::getId, order.getId())
                .eq(TradeOrderDO::getStatus, TradeOrderStatusEnum.UNDELIVERED.getStatus())
                .eq(TradeOrderDO::getGiftClaimStatus, LEGACY_CLAIM_WAIT));
        if (orderUpdated == 0) {
            // 事务回滚，避免 trade_gift_record 与 trade_order 状态分裂
            throw exception(GIFT_CONCURRENT_CONFLICT);
        }

        writeAuditLog(record.getId(), order.getId(), "CLAIM", loginUserId, "MEMBER",
                TradeGiftStatusEnum.UNCLAIMED.getCode(), TradeGiftStatusEnum.CLAIMED.getCode(),
                "收礼人完成领取并填写收货地址");

        // 4. 若规则已冻结且积分归属包含 RECEIVER / BOTH，此时已拿到 receiverUserId，触发幂等发分
        TradeGiftRecordDO latestRecord = tradeGiftRecordMapper.selectById(record.getId());
        if (latestRecord != null) {
            evaluateAndGrantGiftPoints(order, latestRecord);
        }
    }

    @Override
    public AppTradeGiftShareRespVO getGiftShareInfo(Long orderId, Long userId) {
        TradeOrderDO order = tradeOrderMapper.selectByIdAndUserId(orderId, userId);
        if (order == null) {
            throw exception(ORDER_NOT_FOUND);
        }
        if (!Boolean.TRUE.equals(order.getGiftFlag())) {
            throw exception0(400, "该订单不是礼赠订单");
        }
        TradeGiftRecordDO record = ensureGiftRecord(order);
        GiftPolicy policy = loadGiftPolicy();

        boolean paid = Boolean.TRUE.equals(order.getPayStatus());
        boolean shareable = paid && TradeGiftStatusEnum.UNCLAIMED.getCode().equals(record.getGiftStatus())
                && !isExpired(record);

        AppTradeGiftShareRespVO resp = new AppTradeGiftShareRespVO();
        resp.setOrderId(order.getId());
        resp.setOrderNo(order.getNo());
        // 仅已支付订单才暴露有效分享令牌，未支付不得生成可领取入口
        resp.setToken(paid ? record.getGiftToken() : null);
        resp.setGiftMessage(StrUtil.blankToDefault(record.getGiftMessage(), order.getGiftMessage()));
        resp.setStatus(mapLegacyStatus(record.getGiftStatus(), order));
        resp.setGiftStatus(record.getGiftStatus());
        resp.setPayStatus(paid);
        resp.setShareable(shareable);
        resp.setExpireHours(policy.expireHours);
        resp.setExpireTime(record.getExpireTime());
        return resp;
    }

    @Override
    public AppTradeGiftRoleDetailRespVO getGiftDetailByRole(Long orderId, String token, Long loginUserId) {
        if (loginUserId == null) {
            throw exception(GIFT_NO_VIEW_PERMISSION);
        }
        TradeOrderDO order = null;
        if (orderId != null) {
            order = tradeOrderMapper.selectById(orderId);
        } else if (StrUtil.isNotBlank(token)) {
            order = tradeOrderMapper.selectByGiftClaimToken(token);
        }
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            throw exception(ORDER_NOT_FOUND);
        }

        TradeGiftRecordDO record = ensureGiftRecord(order);
        boolean isPayer = Objects.equals(loginUserId, record.getPayerUserId());
        boolean isReceiver = record.getReceiverUserId() != null
                && Objects.equals(loginUserId, record.getReceiverUserId());
        // 严格权限拦截：非送礼人且非该笔礼物收礼人，直接拒绝访问
        if (!isPayer && !isReceiver) {
            throw exception(GIFT_NO_VIEW_PERMISSION);
        }

        String viewRole = isPayer ? ROLE_PAYER : ROLE_RECEIVER;
        GiftPolicy policy = loadGiftPolicy();
        TradeGiftStatusEnum statusEnum = TradeGiftStatusEnum.ofCode(record.getGiftStatus());

        AppTradeGiftRoleDetailRespVO resp = new AppTradeGiftRoleDetailRespVO();
        resp.setViewRole(viewRole);
        resp.setOrderId(order.getId());
        resp.setOrderNo(order.getNo());
        resp.setGiftToken(Boolean.TRUE.equals(order.getPayStatus()) ? record.getGiftToken() : null);
        resp.setGiftStatus(record.getGiftStatus());
        resp.setGiftStatusName(statusEnum != null ? statusEnum.getName() : record.getGiftStatus());
        resp.setOrderStatus(order.getStatus());
        resp.setPayStatus(order.getPayStatus());
        resp.setPayTime(order.getPayTime());
        resp.setExpireTime(record.getExpireTime());
        resp.setClaimTime(record.getClaimTime());
        resp.setGiftMessage(StrUtil.blankToDefault(record.getGiftMessage(), order.getGiftMessage()));
        resp.setPayerDisplayName(resolvePayerDisplayName(record.getPayerUserId()));
        resp.setRequireAdultTip(policy.requireAdultTip);
        resp.setDeliveryTime(order.getDeliveryTime());
        resp.setReceiveTime(order.getReceiveTime());
        resp.setCancelTime(order.getCancelTime());
        resp.setRefundStatus(order.getRefundStatus());

        TradeOrderItemDO item = getFirst(tradeOrderItemMapper.selectListByOrderId(order.getId()));
        if (item != null) {
            resp.setSpuName(item.getSpuName());
            resp.setPicUrl(item.getPicUrl());
            resp.setCount(item.getCount());
        }

        String rName = StrUtil.blankToDefault(record.getReceiverName(), order.getReceiverName());
        String rMobile = StrUtil.blankToDefault(record.getReceiverMobile(), order.getReceiverMobile());
        String rAddr = StrUtil.blankToDefault(record.getReceiverDetailAddress(), order.getReceiverDetailAddress());
        resp.setReceiverAreaId(ObjUtil.defaultIfNull(record.getReceiverAreaId(), order.getReceiverAreaId()));

        if (isPayer) {
            // 送礼人视角：展示支付、退款与积分状态，对收礼人手机号与详细地址脱敏
            resp.setShowPrice(true);
            resp.setPayPrice(order.getPayPrice());
            resp.setRefundPrice(order.getRefundPrice());
            resp.setPointGrantStatus(record.getPointGrantStatus());
            resp.setPointOwner(record.getPointOwner());
            resp.setReceiverName(maskName(rName));
            resp.setReceiverMobile(maskMobile(rMobile));
            resp.setReceiverDetailAddress(maskAddress(rAddr));
        } else {
            // 收礼人视角：展示本人完整收货地址，价格受规则控制，不暴露送礼人其他隐私
            resp.setShowPrice(policy.showPriceToReceiver);
            resp.setPayPrice(policy.showPriceToReceiver ? order.getPayPrice() : null);
            resp.setReceiverName(rName);
            resp.setReceiverMobile(rMobile);
            resp.setReceiverDetailAddress(rAddr);
        }

        // 物流单号与轨迹（如实返回不可用原因，绝不伪造）
        fillLogisticsInfo(order, resp);
        return resp;
    }

    @Override
    public int timeoutGiftOrders() {
        LocalDateTime now = LocalDateTime.now();
        GiftPolicy policy = loadGiftPolicy();
        // 1. 扫描 trade_gift_record 中已到期的 UNCLAIMED 记录
        Set<Long> candidateOrderIds = new LinkedHashSet<>();
        List<TradeGiftRecordDO> expiredRecords = tradeGiftRecordMapper.selectExpiredUnclaimedList(now);
        for (TradeGiftRecordDO record : expiredRecords) {
            candidateOrderIds.add(record.getOrderId());
        }
        // 2. 兼容扫描历史尚未写入 trade_gift_record 的礼赠订单
        LocalDateTime fallbackDeadline = now.minusHours(policy.expireHours);
        List<TradeOrderDO> legacyOrders = tradeOrderMapper.selectList(new LambdaQueryWrapperX<TradeOrderDO>()
                .eq(TradeOrderDO::getGiftFlag, true)
                .eq(TradeOrderDO::getGiftClaimStatus, LEGACY_CLAIM_WAIT)
                .eq(TradeOrderDO::getPayStatus, true)
                .lt(TradeOrderDO::getPayTime, fallbackDeadline));
        for (TradeOrderDO order : legacyOrders) {
            candidateOrderIds.add(order.getId());
        }

        int count = 0;
        for (Long orderId : candidateOrderIds) {
            try {
                if (timeoutSingleGiftOrder(orderId, null, "SYSTEM", "礼赠超时未领取，系统自动触发超时退款")) {
                    count++;
                }
            } catch (Throwable e) {
                log.error("[timeoutGiftOrders][订单({}) 超时处理失败]", orderId, e);
            }
        }
        return count;
    }

    @Override
    public PageResult<TradeGiftRespVO> getGiftPage(TradeGiftPageReqVO reqVO) {
        PageResult<TradeGiftRecordDO> pageResult = tradeGiftRecordMapper.selectPage(reqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }

        List<TradeGiftRecordDO> records = pageResult.getList();
        Set<Long> orderIds = records.stream().map(TradeGiftRecordDO::getOrderId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, TradeOrderDO> orderMap = orderIds.isEmpty() ? Collections.emptyMap()
                : convertMap(tradeOrderMapper.selectBatchIds(orderIds), TradeOrderDO::getId);

        Map<Long, TradeOrderItemDO> firstItemMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<TradeOrderItemDO> items = tradeOrderQueryService.getOrderItemListByOrderId(orderIds);
            for (TradeOrderItemDO item : items) {
                firstItemMap.putIfAbsent(item.getOrderId(), item);
            }
        }

        Set<Long> userIds = new HashSet<>();
        for (TradeGiftRecordDO r : records) {
            if (r.getPayerUserId() != null) {
                userIds.add(r.getPayerUserId());
            }
            if (r.getReceiverUserId() != null) {
                userIds.add(r.getReceiverUserId());
            }
        }
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);

        List<TradeGiftRespVO> voList = new ArrayList<>(records.size());
        for (TradeGiftRecordDO r : records) {
            TradeGiftRespVO vo = new TradeGiftRespVO();
            vo.setId(r.getId());
            vo.setOrderId(r.getOrderId());
            vo.setOrderNo(r.getOrderNo());
            vo.setGiftToken(r.getGiftToken());
            vo.setPayerUserId(r.getPayerUserId());
            vo.setReceiverUserId(r.getReceiverUserId());
            MemberUserRespDTO payer = userMap.get(r.getPayerUserId());
            MemberUserRespDTO receiver = r.getReceiverUserId() != null ? userMap.get(r.getReceiverUserId()) : null;
            vo.setPayerNickname(payer != null ? payer.getNickname() : null);
            vo.setReceiverNickname(receiver != null ? receiver.getNickname() : null);
            vo.setGiftStatus(r.getGiftStatus());
            vo.setGiftMessage(r.getGiftMessage());
            vo.setExpireTime(r.getExpireTime());
            vo.setClaimTime(r.getClaimTime());
            vo.setReceiverName(r.getReceiverName());
            vo.setReceiverMobile(r.getReceiverMobile());
            vo.setReceiverDetailAddress(r.getReceiverDetailAddress());
            vo.setPointGrantStatus(r.getPointGrantStatus());
            vo.setPointOwner(r.getPointOwner());
            vo.setPointPayerGranted(r.getPointPayerGranted());
            vo.setPointReceiverGranted(r.getPointReceiverGranted());
            vo.setVersion(r.getVersion());
            vo.setRemark(r.getRemark());
            vo.setCreateTime(r.getCreateTime());

            TradeOrderDO order = orderMap.get(r.getOrderId());
            if (order != null) {
                vo.setPayPrice(order.getPayPrice());
                vo.setPayStatus(order.getPayStatus());
                vo.setPayTime(order.getPayTime());
                vo.setOrderStatus(order.getStatus());
                vo.setLogisticsNo(order.getLogisticsNo());
                vo.setDeliveryTime(order.getDeliveryTime());
                vo.setRefundStatus(order.getRefundStatus());
                vo.setRefundPrice(order.getRefundPrice());
                vo.setProductCount(order.getProductCount());
            }
            TradeOrderItemDO item = firstItemMap.get(r.getOrderId());
            if (item != null) {
                vo.setSpuName(item.getSpuName());
            }
            voList.add(vo);
        }
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualTimeoutGift(TradeGiftManualActionReqVO reqVO, Long operatorId) {
        return timeoutSingleGiftOrder(reqVO.getOrderId(), operatorId, "ADMIN", reqVO.getReason());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualCancelGift(TradeGiftManualActionReqVO reqVO, Long operatorId) {
        TradeOrderDO order = tradeOrderMapper.selectById(reqVO.getOrderId());
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            throw exception(ORDER_NOT_FOUND);
        }
        TradeGiftRecordDO record = ensureGiftRecord(order);
        String expectedStatus = record.getGiftStatus();
        if (!TradeGiftStatusEnum.UNCLAIMED.getCode().equals(expectedStatus)
                && !TradeGiftStatusEnum.UNPAID.getCode().equals(expectedStatus)) {
            throw exception(GIFT_CONCURRENT_CONFLICT);
        }

        TradeGiftRecordDO updateObj = new TradeGiftRecordDO()
                .setGiftStatus(TradeGiftStatusEnum.CANCELED.getCode())
                .setRemark(reqVO.getReason());
        int updated = tradeGiftRecordMapper.updateByIdAndStatusAndVersion(
                record.getId(), expectedStatus, record.getVersion(), updateObj);
        if (updated == 0) {
            throw exception(GIFT_CONCURRENT_CONFLICT);
        }

        if (Boolean.TRUE.equals(order.getPayStatus())) {
            tradeOrderUpdateService.cancelGiftTimeoutOrder(order.getId());
        } else {
            tradeOrderMapper.update(new TradeOrderDO().setGiftClaimStatus(LEGACY_CLAIM_EXPIRED),
                    new LambdaUpdateWrapper<TradeOrderDO>().eq(TradeOrderDO::getId, order.getId()));
        }

        writeAuditLog(record.getId(), order.getId(), "MANUAL_CANCEL", operatorId, "ADMIN",
                expectedStatus, TradeGiftStatusEnum.CANCELED.getCode(), reqVO.getReason());

        TradeGiftRecordDO latest = tradeGiftRecordMapper.selectById(record.getId());
        if (latest != null) {
            reverseGiftPointsIfNeeded(order, latest, "manual-cancel:" + order.getId());
        }
        return true;
    }

    // ========== 生命周期钩子实现 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onGiftOrderCreated(TradeOrderDO order) {
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            return;
        }
        ensureGiftRecord(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onGiftOrderPaid(TradeOrderDO order) {
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            return;
        }
        TradeGiftRecordDO record = ensureGiftRecord(order);
        GiftPolicy policy = loadGiftPolicy();
        LocalDateTime payTime = ObjUtil.defaultIfNull(order.getPayTime(), LocalDateTime.now());
        LocalDateTime expireTime = payTime.plusHours(policy.expireHours);

        if (TradeGiftStatusEnum.UNPAID.getCode().equals(record.getGiftStatus())) {
            TradeGiftRecordDO updateObj = new TradeGiftRecordDO()
                    .setGiftStatus(TradeGiftStatusEnum.UNCLAIMED.getCode())
                    .setExpireTime(expireTime);
            int updated = tradeGiftRecordMapper.updateByIdAndStatusAndVersion(
                    record.getId(), TradeGiftStatusEnum.UNPAID.getCode(), record.getVersion(), updateObj);
            if (updated > 0) {
                record = tradeGiftRecordMapper.selectById(record.getId());
            }
        }
        if (record != null) {
            evaluateAndGrantGiftPoints(order, record);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onGiftOrderCanceled(TradeOrderDO order, String reason) {
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            return;
        }
        TradeGiftRecordDO record = tradeGiftRecordMapper.selectByOrderId(order.getId());
        if (record == null) {
            return;
        }
        String before = record.getGiftStatus();
        if (!TradeGiftStatusEnum.EXPIRED.getCode().equals(before)
                && !TradeGiftStatusEnum.REFUNDED.getCode().equals(before)
                && !TradeGiftStatusEnum.CANCELED.getCode().equals(before)) {
            tradeGiftRecordMapper.updateById(new TradeGiftRecordDO()
                    .setId(record.getId())
                    .setGiftStatus(TradeGiftStatusEnum.CANCELED.getCode())
                    .setRemark(StrUtil.blankToDefault(reason, "礼赠订单已取消")));
            writeAuditLog(record.getId(), order.getId(), "CANCEL", null, "SYSTEM",
                    before, TradeGiftStatusEnum.CANCELED.getCode(), StrUtil.blankToDefault(reason, "订单取消"));
        }
        TradeGiftRecordDO latest = tradeGiftRecordMapper.selectById(record.getId());
        if (latest != null) {
            reverseGiftPointsIfNeeded(order, latest, "cancel:" + order.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onGiftOrderRefunded(TradeOrderDO order, String idempotentKey) {
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            return;
        }
        TradeGiftRecordDO record = ensureGiftRecord(order);
        String before = record.getGiftStatus();
        if (!TradeGiftStatusEnum.REFUNDED.getCode().equals(before)) {
            tradeGiftRecordMapper.updateById(new TradeGiftRecordDO()
                    .setId(record.getId())
                    .setGiftStatus(TradeGiftStatusEnum.REFUNDED.getCode())
                    .setRemark("礼赠订单退款成功，终态更新为 REFUNDED"));
            writeAuditLog(record.getId(), order.getId(), "REFUND", null, "SYSTEM",
                    before, TradeGiftStatusEnum.REFUNDED.getCode(),
                    "售后退款成功回调(" + StrUtil.nullToEmpty(idempotentKey) + ")");
        }
        TradeGiftRecordDO latest = tradeGiftRecordMapper.selectById(record.getId());
        if (latest != null) {
            reverseGiftPointsIfNeeded(order, latest, idempotentKey);
        }
    }

    // ========== 内部核心方法 ==========

    /**
     * 单笔超时处理：先原子抢占 trade_gift_record 状态 UNCLAIMED -> EXPIRED，
     * 仅抢占成功的一方才会触发订单取消和退款，彻底杜绝与收礼领取并发冲突。
     */
    @Transactional(rollbackFor = Exception.class)
    protected boolean timeoutSingleGiftOrder(Long orderId, Long operatorId, String operatorType, String reason) {
        TradeOrderDO order = tradeOrderMapper.selectById(orderId);
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            return false;
        }
        TradeGiftRecordDO record = ensureGiftRecord(order);
        if (!TradeGiftStatusEnum.UNCLAIMED.getCode().equals(record.getGiftStatus())) {
            return false;
        }

        // 原子条件抢占终态：与 claimGift 竞争同一行记录
        TradeGiftRecordDO updateObj = new TradeGiftRecordDO()
                .setGiftStatus(TradeGiftStatusEnum.EXPIRED.getCode())
                .setRemark(reason);
        int updated = tradeGiftRecordMapper.updateByIdAndStatusAndVersion(
                record.getId(), TradeGiftStatusEnum.UNCLAIMED.getCode(), record.getVersion(), updateObj);
        if (updated == 0) {
            log.info("[timeoutSingleGiftOrder][订单({}) 抢占超时终态失败，可能已被收礼人抢先领取]", orderId);
            return false;
        }

        // 抢占成功后再触发取消与退款
        if (Boolean.TRUE.equals(order.getPayStatus())) {
            tradeOrderUpdateService.cancelGiftTimeoutOrder(order.getId());
        }
        String actionType = "ADMIN".equals(operatorType) ? "MANUAL_TIMEOUT" : "TIMEOUT";
        writeAuditLog(record.getId(), order.getId(), actionType, operatorId, operatorType,
                TradeGiftStatusEnum.UNCLAIMED.getCode(), TradeGiftStatusEnum.EXPIRED.getCode(), reason);

        TradeGiftRecordDO latest = tradeGiftRecordMapper.selectById(record.getId());
        if (latest != null) {
            reverseGiftPointsIfNeeded(order, latest, "timeout:" + order.getId());
        }
        return true;
    }

    /**
     * 礼赠积分归属适配器（FR-063 / OQ-011）：
     * 仅当 oq011.gift.policy 已冻结（frozen == true）且 pointOwner 明确为 PAYER / RECEIVER / BOTH 时才发分；
     * 否则标记 point_grant_status = PENDING_CONFIRM，绝不擅自发放。
     */
    private void evaluateAndGrantGiftPoints(TradeOrderDO order, TradeGiftRecordDO record) {
        if (TradeGiftPointGrantStatusEnum.REVERSED.getCode().equals(record.getPointGrantStatus())) {
            return;
        }
        GiftPolicy policy = loadGiftPolicy();
        if (!policy.frozen || !isExplicitPointOwner(policy.pointOwner)) {
            if (!TradeGiftPointGrantStatusEnum.PENDING_CONFIRM.getCode().equals(record.getPointGrantStatus())) {
                tradeGiftRecordMapper.updateById(new TradeGiftRecordDO()
                        .setId(record.getId())
                        .setPointGrantStatus(TradeGiftPointGrantStatusEnum.PENDING_CONFIRM.getCode())
                        .setPointOwner(POINT_OWNER_PENDING));
                writeAuditLog(record.getId(), order.getId(), "POINT_PENDING", null, "SYSTEM",
                        record.getPointGrantStatus(), TradeGiftPointGrantStatusEnum.PENDING_CONFIRM.getCode(),
                        "oq011.gift.policy 未冻结或 pointOwner 待确认，暂不发放礼赠积分");
            }
            return;
        }

        int rewardPoint = resolveRewardPoint(order, policy);
        if (rewardPoint <= 0) {
            return;
        }

        int payerGranted = ObjUtil.defaultIfNull(record.getPointPayerGranted(), 0);
        int receiverGranted = ObjUtil.defaultIfNull(record.getPointReceiverGranted(), 0);
        boolean changed = false;

        if ((POINT_OWNER_PAYER.equals(policy.pointOwner) || POINT_OWNER_BOTH.equals(policy.pointOwner))
                && payerGranted <= 0 && record.getPayerUserId() != null) {
            String bizId = "gift:give:" + order.getId() + ":" + record.getPayerUserId();
            boolean ok = memberPointApi.addPointIdempotent(record.getPayerUserId(), rewardPoint,
                    MemberPointBizTypeEnum.GIFT_GIVE.getType(), bizId);
            if (ok) {
                payerGranted = rewardPoint;
                changed = true;
            }
        }

        if ((POINT_OWNER_RECEIVER.equals(policy.pointOwner) || POINT_OWNER_BOTH.equals(policy.pointOwner))
                && receiverGranted <= 0 && record.getReceiverUserId() != null) {
            String bizId = "gift:give:" + order.getId() + ":" + record.getReceiverUserId();
            boolean ok = memberPointApi.addPointIdempotent(record.getReceiverUserId(), rewardPoint,
                    MemberPointBizTypeEnum.GIFT_GIVE.getType(), bizId);
            if (ok) {
                receiverGranted = rewardPoint;
                changed = true;
            }
        }

        if (changed) {
            tradeGiftRecordMapper.updateById(new TradeGiftRecordDO()
                    .setId(record.getId())
                    .setPointGrantStatus(TradeGiftPointGrantStatusEnum.GRANTED.getCode())
                    .setPointOwner(policy.pointOwner)
                    .setPointAmount(rewardPoint)
                    .setPointPayerGranted(payerGranted)
                    .setPointReceiverGranted(receiverGranted));
            writeAuditLog(record.getId(), order.getId(), "POINT_GRANT", null, "SYSTEM",
                    record.getPointGrantStatus(), TradeGiftPointGrantStatusEnum.GRANTED.getCode(),
                    String.format("礼赠积分发放成功(owner=%s, payer=%d, receiver=%d)",
                            policy.pointOwner, payerGranted, receiverGranted));
        }
    }

    /**
     * 礼赠取消/超时/退款后，对已发放的礼赠积分幂等扣回一次（GIFT_GIVE_CANCEL）
     */
    private void reverseGiftPointsIfNeeded(TradeOrderDO order, TradeGiftRecordDO record, String idempotentKey) {
        if (!TradeGiftPointGrantStatusEnum.GRANTED.getCode().equals(record.getPointGrantStatus())) {
            return;
        }
        int payerGranted = ObjUtil.defaultIfNull(record.getPointPayerGranted(), 0);
        int receiverGranted = ObjUtil.defaultIfNull(record.getPointReceiverGranted(), 0);

        if (payerGranted > 0 && record.getPayerUserId() != null) {
            String bizId = "gift:give:cancel:" + order.getId() + ":" + record.getPayerUserId();
            memberPointApi.reducePointIdempotent(record.getPayerUserId(), payerGranted,
                    MemberPointBizTypeEnum.GIFT_GIVE_CANCEL.getType(), bizId);
        }
        if (receiverGranted > 0 && record.getReceiverUserId() != null) {
            String bizId = "gift:give:cancel:" + order.getId() + ":" + record.getReceiverUserId();
            memberPointApi.reducePointIdempotent(record.getReceiverUserId(), receiverGranted,
                    MemberPointBizTypeEnum.GIFT_GIVE_CANCEL.getType(), bizId);
        }

        tradeGiftRecordMapper.updateById(new TradeGiftRecordDO()
                .setId(record.getId())
                .setPointGrantStatus(TradeGiftPointGrantStatusEnum.REVERSED.getCode()));
        writeAuditLog(record.getId(), order.getId(), "POINT_REVERSE", null, "SYSTEM",
                TradeGiftPointGrantStatusEnum.GRANTED.getCode(),
                TradeGiftPointGrantStatusEnum.REVERSED.getCode(),
                "礼赠退款/取消扣回已发积分(" + StrUtil.nullToEmpty(idempotentKey) + ")");
    }

    /**
     * 确保礼赠记录存在（兼容历史已创建礼赠订单的懒初始化）
     */
    private TradeGiftRecordDO ensureGiftRecord(TradeOrderDO order) {
        TradeGiftRecordDO existing = tradeGiftRecordMapper.selectByOrderId(order.getId());
        if (existing != null) {
            // 若订单已被支付但记录仍是 UNPAID，同步推进到 UNCLAIMED
            if (Boolean.TRUE.equals(order.getPayStatus())
                    && TradeGiftStatusEnum.UNPAID.getCode().equals(existing.getGiftStatus())) {
                GiftPolicy policy = loadGiftPolicy();
                LocalDateTime expireTime = ObjUtil.defaultIfNull(order.getPayTime(), LocalDateTime.now())
                        .plusHours(policy.expireHours);
                tradeGiftRecordMapper.updateByIdAndStatusAndVersion(
                        existing.getId(), TradeGiftStatusEnum.UNPAID.getCode(), existing.getVersion(),
                        new TradeGiftRecordDO()
                                .setGiftStatus(TradeGiftStatusEnum.UNCLAIMED.getCode())
                                .setExpireTime(expireTime));
                existing = tradeGiftRecordMapper.selectById(existing.getId());
            }
            return existing;
        }

        GiftPolicy policy = loadGiftPolicy();
        String token = StrUtil.blankToDefault(order.getGiftClaimToken(), IdUtil.fastSimpleUUID());
        String initialStatus = deriveInitialGiftStatus(order);
        LocalDateTime expireTime = Boolean.TRUE.equals(order.getPayStatus())
                ? ObjUtil.defaultIfNull(order.getPayTime(), LocalDateTime.now()).plusHours(policy.expireHours)
                : null;

        TradeGiftRecordDO created = TradeGiftRecordDO.builder()
                .orderId(order.getId())
                .orderNo(StrUtil.nullToEmpty(order.getNo()))
                .giftToken(token)
                .payerUserId(order.getUserId())
                .receiverUserId(null)
                .giftStatus(initialStatus)
                .giftMessage(StrUtil.nullToEmpty(order.getGiftMessage()))
                .expireTime(expireTime)
                .claimTime(order.getGiftClaimTime())
                .receiverName(StrUtil.nullToEmpty(order.getReceiverName()))
                .receiverMobile(StrUtil.nullToEmpty(order.getReceiverMobile()))
                .receiverAreaId(order.getReceiverAreaId())
                .receiverDetailAddress(StrUtil.nullToEmpty(order.getReceiverDetailAddress()))
                .pointGrantStatus(TradeGiftPointGrantStatusEnum.NONE.getCode())
                .pointOwner(POINT_OWNER_PENDING)
                .pointAmount(0)
                .pointPayerGranted(0)
                .pointReceiverGranted(0)
                .version(0)
                .remark("")
                .build();
        try {
            tradeGiftRecordMapper.insert(created);
            return created;
        } catch (Exception ex) {
            // 并发插入命中唯一键时回查已有记录
            TradeGiftRecordDO retry = tradeGiftRecordMapper.selectByOrderId(order.getId());
            if (retry != null) {
                return retry;
            }
            throw ex;
        }
    }

    private String deriveInitialGiftStatus(TradeOrderDO order) {
        if (!Boolean.TRUE.equals(order.getPayStatus())) {
            return TradeOrderStatusEnum.isCanceled(order.getStatus())
                    ? TradeGiftStatusEnum.CANCELED.getCode()
                    : TradeGiftStatusEnum.UNPAID.getCode();
        }
        if (Objects.equals(TradeOrderRefundStatusEnum.ALL.getStatus(), order.getRefundStatus())) {
            return TradeGiftStatusEnum.REFUNDED.getCode();
        }
        if (Objects.equals(LEGACY_CLAIM_EXPIRED, order.getGiftClaimStatus())) {
            return TradeGiftStatusEnum.EXPIRED.getCode();
        }
        if (TradeOrderStatusEnum.isCanceled(order.getStatus())) {
            return TradeGiftStatusEnum.CANCELED.getCode();
        }
        if (Objects.equals(LEGACY_CLAIM_CLAIMED, order.getGiftClaimStatus())
                || Objects.equals(2, order.getGiftClaimStatus())) {
            return TradeGiftStatusEnum.CLAIMED.getCode();
        }
        return TradeGiftStatusEnum.UNCLAIMED.getCode();
    }

    private TradeOrderDO validateGiftOrderByToken(String token) {
        if (StrUtil.isBlank(token)) {
            throw exception0(400, "礼赠链接不完整");
        }
        TradeGiftRecordDO record = tradeGiftRecordMapper.selectByGiftToken(token);
        TradeOrderDO order = record != null
                ? tradeOrderMapper.selectById(record.getOrderId())
                : tradeOrderMapper.selectByGiftClaimToken(token);
        if (order == null || !Boolean.TRUE.equals(order.getGiftFlag())) {
            throw exception(GIFT_EXPIRED_OR_CANCELED);
        }
        return order;
    }

    private void fillLogisticsInfo(TradeOrderDO order, AppTradeGiftRoleDetailRespVO resp) {
        if (StrUtil.isBlank(order.getLogisticsNo()) || order.getDeliveryTime() == null) {
            resp.setLogisticsTracks(Collections.emptyList());
            if (TradeOrderStatusEnum.isCanceled(order.getStatus())
                    || !isRefundNone(order.getRefundStatus())) {
                resp.setLogisticsUnavailableReason("礼赠订单已取消或退款，无需发货");
            } else {
                resp.setLogisticsUnavailableReason("品牌方正在安排发货，暂未生成物流轨迹");
            }
            return;
        }
        resp.setLogisticsNo(order.getLogisticsNo());
        try {
            List<ExpressTrackRespDTO> tracks = tradeOrderQueryService.getExpressTrackList(order.getId());
            if (CollUtil.isEmpty(tracks)) {
                resp.setLogisticsTracks(Collections.emptyList());
                resp.setLogisticsUnavailableReason("已发货，物流公司尚未回传轨迹，请凭单号稍后查询");
            } else {
                resp.setLogisticsTracks(tracks);
            }
        } catch (Throwable ex) {
            log.warn("[fillLogisticsInfo][订单({}) 查询物流轨迹失败: {}]", order.getId(), ex.getMessage());
            resp.setLogisticsTracks(Collections.emptyList());
            resp.setLogisticsUnavailableReason("外部物流查询暂不可用，请凭物流单号联系客服或稍后刷新");
        }
    }

    private GiftPolicy loadGiftPolicy() {
        GiftPolicy policy = new GiftPolicy();
        policy.expireHours = claimTimeoutDays != null && claimTimeoutDays > 0
                ? claimTimeoutDays * 24 : DEFAULT_EXPIRE_HOURS;
        try {
            MallRuleConfigDO config = mallRuleConfigService.getByKey(RULE_KEY_GIFT_POLICY);
            policy.frozen = config != null && Boolean.TRUE.equals(config.getFrozen());
            Map<String, Object> map = mallRuleConfigService.getRuleMap(RULE_KEY_GIFT_POLICY);
            if (CollUtil.isNotEmpty(map)) {
                Object expireHours = map.get("expireHours");
                if (expireHours instanceof Number) {
                    int h = ((Number) expireHours).intValue();
                    if (h > 0) {
                        policy.expireHours = h;
                    }
                }
                if (map.get("showPriceToReceiver") instanceof Boolean) {
                    policy.showPriceToReceiver = (Boolean) map.get("showPriceToReceiver");
                }
                if (map.get("requireAdultTip") instanceof Boolean) {
                    policy.requireAdultTip = (Boolean) map.get("requireAdultTip");
                }
                if (map.get("pointOwner") != null) {
                    policy.pointOwner = String.valueOf(map.get("pointOwner")).trim().toUpperCase();
                }
                if (map.get("rewardPoint") instanceof Number) {
                    policy.rewardPoint = ((Number) map.get("rewardPoint")).intValue();
                }
            }
        } catch (Throwable ex) {
            log.warn("[loadGiftPolicy][读取 oq011.gift.policy 失败，回退安全默认态: {}]", ex.getMessage());
        }
        return policy;
    }

    private int resolveRewardPoint(TradeOrderDO order, GiftPolicy policy) {
        if (policy.rewardPoint != null && policy.rewardPoint > 0) {
            return policy.rewardPoint;
        }
        if (order.getGivePoint() != null && order.getGivePoint() > 0) {
            return order.getGivePoint();
        }
        return 0;
    }

    private boolean isExplicitPointOwner(String owner) {
        return POINT_OWNER_PAYER.equals(owner)
                || POINT_OWNER_RECEIVER.equals(owner)
                || POINT_OWNER_BOTH.equals(owner);
    }

    private boolean isRecordClaimable(TradeOrderDO order, TradeGiftRecordDO record) {
        if (!Boolean.TRUE.equals(order.getPayStatus())) {
            return false;
        }
        if (!TradeGiftStatusEnum.UNCLAIMED.getCode().equals(record.getGiftStatus())) {
            return false;
        }
        if (isExpired(record)) {
            return false;
        }
        return !TradeOrderStatusEnum.isCanceled(order.getStatus())
                && isRefundNone(order.getRefundStatus());
    }

    private boolean isRefundNone(Integer refundStatus) {
        return refundStatus == null || Objects.equals(TradeOrderRefundStatusEnum.NONE.getStatus(), refundStatus);
    }

    private boolean isExpired(TradeGiftRecordDO record) {
        return record.getExpireTime() != null && LocalDateTime.now().isAfter(record.getExpireTime());
    }

    private boolean isTerminalInvalidStatus(String status) {
        return TradeGiftStatusEnum.EXPIRED.getCode().equals(status)
                || TradeGiftStatusEnum.CANCELED.getCode().equals(status)
                || TradeGiftStatusEnum.REFUNDED.getCode().equals(status);
    }

    private String resolveUnavailableReason(TradeOrderDO order, TradeGiftRecordDO record) {
        if (!Boolean.TRUE.equals(order.getPayStatus())
                || TradeGiftStatusEnum.UNPAID.getCode().equals(record.getGiftStatus())) {
            return "礼物尚未支付成功，暂不可领取";
        }
        if (TradeGiftStatusEnum.CLAIMED.getCode().equals(record.getGiftStatus())) {
            return "该礼物已被领取";
        }
        if (TradeGiftStatusEnum.REFUNDED.getCode().equals(record.getGiftStatus())) {
            return "礼物订单已退款，无法领取";
        }
        if (TradeGiftStatusEnum.CANCELED.getCode().equals(record.getGiftStatus())) {
            return "礼物订单已取消，无法领取";
        }
        if (TradeGiftStatusEnum.EXPIRED.getCode().equals(record.getGiftStatus()) || isExpired(record)) {
            return "礼物已超过领取有效期，无法领取";
        }
        return "礼物当前不可领取";
    }

    private Integer mapLegacyStatus(String giftStatus, TradeOrderDO order) {
        if (TradeGiftStatusEnum.CLAIMED.getCode().equals(giftStatus)) {
            return order.getDeliveryTime() != null ? 2 : 1;
        }
        if (isTerminalInvalidStatus(giftStatus)) {
            return 3;
        }
        return 0;
    }

    private String resolvePayerDisplayName(Long payerUserId) {
        if (payerUserId == null) {
            return "品牌好友";
        }
        try {
            MemberUserRespDTO user = memberUserApi.getUser(payerUserId);
            if (user != null && StrUtil.isNotBlank(user.getNickname())) {
                return maskName(user.getNickname());
            }
        } catch (Throwable ignored) {
        }
        return "品牌好友";
    }

    private void writeAuditLog(Long recordId, Long orderId, String actionType, Long operatorId,
                               String operatorType, String beforeStatus, String afterStatus, String reason) {
        tradeGiftAuditLogMapper.insert(TradeGiftAuditLogDO.builder()
                .giftRecordId(recordId)
                .orderId(orderId)
                .actionType(actionType)
                .operatorId(operatorId)
                .operatorType(operatorType)
                .beforeStatus(StrUtil.nullToEmpty(beforeStatus))
                .afterStatus(StrUtil.nullToEmpty(afterStatus))
                .reason(StrUtil.maxLength(StrUtil.nullToEmpty(reason), 500))
                .build());
    }

    private String maskName(String name) {
        if (StrUtil.isBlank(name)) {
            return null;
        }
        if (name.length() <= 1) {
            return name;
        }
        return name.substring(0, 1) + "**";
    }

    private String maskMobile(String mobile) {
        if (StrUtil.isBlank(mobile)) {
            return null;
        }
        if (mobile.length() >= 7) {
            return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
        }
        return "****";
    }

    private String maskAddress(String address) {
        if (StrUtil.isBlank(address)) {
            return null;
        }
        if (address.length() <= 4) {
            return "****";
        }
        return address.substring(0, 4) + "****";
    }

    private static class GiftPolicy {
        boolean frozen = false;
        int expireHours = DEFAULT_EXPIRE_HOURS;
        boolean showPriceToReceiver = false;
        boolean requireAdultTip = true;
        String pointOwner = POINT_OWNER_PENDING;
        Integer rewardPoint = null;
    }

}
