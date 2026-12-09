package cn.iocoder.yudao.module.trade.service.referral;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import cn.iocoder.yudao.module.trade.controller.admin.referral.vo.*;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralBindReqVO;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralEntryRespVO;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralRecordRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.referral.TradeMemberReferralAuditDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.referral.TradeMemberReferralDO;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.referral.TradeMemberReferralAuditMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.referral.TradeMemberReferralMapper;
import cn.iocoder.yudao.module.trade.enums.referral.TradeMemberReferralStatusEnum;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.AfterSaleRefundContext;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.module.trade.enums.ErrorCodeConstants.*;

/**
 * 普通会员单层积分推荐 Service 实现类（FR-070 ~ FR-072）
 */
@Service
@Validated
@Slf4j
public class TradeMemberReferralServiceImpl implements TradeMemberReferralService {

    private static final String RULE_KEY = "oq012.referral.policy";
    private static final String ENTRY_PREFIX = "REF";
    private static final int DEFAULT_MIN_FIRST_ORDER_CENT = 100;
    private static final int DEFAULT_REWARD_POINT = 50;

    /**
     * 暂存注册前点击推荐入口的手机号 -> 入口码，配合 MemberRegisteredEvent 自动补绑
     */
    private final Map<String, String> pendingReferralMap = new ConcurrentHashMap<>();

    @Resource
    private TradeMemberReferralMapper referralMapper;
    @Resource
    private TradeMemberReferralAuditMapper auditMapper;
    @Resource
    private TradeOrderMapper tradeOrderMapper;
    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private MemberPointApi memberPointApi;
    @Resource
    private MallRuleConfigService mallRuleConfigService;

    @Override
    public AppTradeReferralEntryRespVO getMyEntry(Long userId) {
        Map<String, Object> policy = getPolicyMap();
        int minFirstOrderCent = getIntPolicy(policy, "minFirstOrderCent", DEFAULT_MIN_FIRST_ORDER_CENT);
        int rewardPoint = getIntPolicy(policy, "rewardPoint", DEFAULT_REWARD_POINT);
        int ruleVersion = getRuleVersion();

        String entryCode = buildEntryCode(userId);
        Long totalInvitedCount = referralMapper.selectCountByReferrer(userId);
        List<TradeMemberReferralDO> rewardedList = referralMapper.selectListByReferrerAndStatus(
                userId, TradeMemberReferralStatusEnum.REWARDED.getStatus());
        int totalRewardPoint = rewardedList.stream()
                .mapToInt(r -> r.getRewardPoint() != null ? r.getRewardPoint() : 0)
                .sum();

        AppTradeReferralEntryRespVO respVO = new AppTradeReferralEntryRespVO();
        respVO.setEntryCode(entryCode);
        respVO.setSharePath("/pages/index/index?refCode=" + entryCode);
        respVO.setSingleLayerOnly(true);
        respVO.setMinFirstOrderCent(minFirstOrderCent);
        respVO.setRewardPoint(rewardPoint);
        respVO.setRuleVersion(ruleVersion);
        respVO.setRuleSummary(StrUtil.format("单层积分推荐：邀请新客注册并完成实付满 {} 元的有效首购，推荐人可获 {} 积分（仅限单层，不含现金佣金）",
                String.format("%.2f", minFirstOrderCent / 100.0), rewardPoint));
        respVO.setTotalInvitedCount(totalInvitedCount != null ? totalInvitedCount : 0L);
        respVO.setTotalRewardPoint(totalRewardPoint);
        return respVO;
    }

    @Override
    public PageResult<AppTradeReferralRecordRespVO> getAppReferralPage(Long referrerUserId, PageParam pageParam) {
        PageResult<TradeMemberReferralDO> pageResult = referralMapper.selectPageByReferrer(referrerUserId, pageParam);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return PageResult.empty(pageResult.getTotal());
        }
        Set<Long> inviteeIds = convertSet(pageResult.getList(), TradeMemberReferralDO::getInviteeUserId);
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(inviteeIds);

        List<AppTradeReferralRecordRespVO> voList = pageResult.getList().stream().map(record -> {
            AppTradeReferralRecordRespVO vo = new AppTradeReferralRecordRespVO();
            vo.setId(record.getId());
            MemberUserRespDTO invitee = userMap.get(record.getInviteeUserId());
            vo.setInviteeNickname(maskNickname(invitee != null ? invitee.getNickname() : null));
            vo.setInviteeMobile(invitee != null && StrUtil.isNotBlank(invitee.getMobile())
                    ? DesensitizedUtil.mobilePhone(invitee.getMobile()) : "");
            vo.setEntryCode(record.getEntryCode());
            vo.setStatus(record.getStatus());
            vo.setStatusName(TradeMemberReferralStatusEnum.getNameByStatus(record.getStatus()));
            vo.setFirstOrderId(record.getFirstOrderId());
            vo.setRewardPoint(record.getRewardPoint());
            vo.setRewardTime(record.getRewardTime());
            vo.setRevokeTime(record.getRevokeTime());
            vo.setRuleVersion(record.getRuleVersion());
            vo.setRemark(record.getRemark());
            vo.setCreateTime(record.getCreateTime());
            return vo;
        }).toList();
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TradeMemberReferralDO bindReferral(Long inviteeUserId, AppTradeReferralBindReqVO reqVO) {
        Long referrerUserId = reqVO.getReferrerUserId();
        String entryCode = StrUtil.trimToEmpty(reqVO.getEntryCode());
        if (referrerUserId == null && StrUtil.isNotBlank(entryCode)) {
            referrerUserId = parseReferrerUserId(entryCode);
        }
        if (referrerUserId == null || referrerUserId <= 0) {
            throw exception(REFERRAL_ENTRY_CODE_INVALID);
        }
        if (StrUtil.isBlank(entryCode)) {
            entryCode = buildEntryCode(referrerUserId);
        }

        // 1. 拦截自我推荐
        if (Objects.equals(referrerUserId, inviteeUserId)) {
            log.warn("[bindReferral][拦截自我推荐 userId({}) entryCode({})]", inviteeUserId, entryCode);
            throw exception(REFERRAL_SELF_NOT_ALLOWED);
        }

        // 2. 校验推荐人存在
        MemberUserRespDTO referrer = memberUserApi.getUser(referrerUserId);
        if (referrer == null) {
            throw exception(REFERRAL_ENTRY_CODE_INVALID);
        }

        // 3. 拦截重复绑定（保证每个被推荐人单层、单次绑定）
        TradeMemberReferralDO existing = referralMapper.selectByInviteeUserId(inviteeUserId);
        if (existing != null) {
            throw exception(REFERRAL_ALREADY_BOUND);
        }

        // 4. 拦截非新客（已有已支付历史订单的用户不符合新客户定义）
        Long paidOrderCount = tradeOrderMapper.selectCount(new LambdaQueryWrapperX<TradeOrderDO>()
                .eq(TradeOrderDO::getUserId, inviteeUserId)
                .eq(TradeOrderDO::getPayStatus, true));
        if (paidOrderCount != null && paidOrderCount > 0) {
            log.warn("[bindReferral][拦截非新客 userId({}) paidOrderCount({})]", inviteeUserId, paidOrderCount);
            throw exception(REFERRAL_TARGET_NOT_NEW_USER);
        }

        // 5. 创建单层推荐关系，初始状态为待有效首购（关系建立 != 获得奖励）
        TradeMemberReferralDO referral = TradeMemberReferralDO.builder()
                .referrerUserId(referrerUserId)
                .inviteeUserId(inviteeUserId)
                .entryCode(entryCode)
                .status(TradeMemberReferralStatusEnum.BOUND_WAIT_FIRST_ORDER.getStatus())
                .firstOrderPayPrice(0)
                .rewardPoint(0)
                .ruleVersion(getRuleVersion())
                .remark("已建立单层推荐关系，待完成有效首购")
                .build();
        referralMapper.insert(referral);
        return referral;
    }

    @Override
    public void cachePendingReferral(String mobile, String entryCode) {
        if (StrUtil.isNotBlank(mobile) && StrUtil.isNotBlank(entryCode)) {
            pendingReferralMap.put(mobile, entryCode);
        }
    }

    @Override
    public void tryAutoBindOnRegister(Long userId, String mobile) {
        if (userId == null || StrUtil.isBlank(mobile)) {
            return;
        }
        String entryCode = pendingReferralMap.remove(mobile);
        if (StrUtil.isBlank(entryCode)) {
            return;
        }
        try {
            AppTradeReferralBindReqVO reqVO = new AppTradeReferralBindReqVO();
            reqVO.setEntryCode(entryCode);
            bindReferral(userId, reqVO);
            log.info("[tryAutoBindOnRegister][注册自动补绑推荐关系成功 userId({}) entryCode({})]", userId, entryCode);
        } catch (Exception ex) {
            log.warn("[tryAutoBindOnRegister][注册自动补绑推荐关系跳过 userId({}) entryCode({}) reason({})]",
                    userId, entryCode, ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleFirstOrderPaid(TradeOrderDO order) {
        if (order == null || order.getUserId() == null) {
            return;
        }
        TradeMemberReferralDO referral = referralMapper.selectByInviteeUserId(order.getUserId());
        if (referral == null) {
            return;
        }
        // 仅 BOUND_WAIT_FIRST_ORDER 状态允许触发，保证每位被推荐人最多发奖一次、非首购绝不重复发奖
        if (!TradeMemberReferralStatusEnum.BOUND_WAIT_FIRST_ORDER.getStatus().equals(referral.getStatus())) {
            return;
        }

        // 安全拦截：oq012 未经甲方冻结确认时不发放推荐积分，保持 BOUND_WAIT_FIRST_ORDER 并留档首单，
        // 待规则冻结后可通过管理端 reprocessPendingRewards 补发或由后续达标首购触发发奖
        if (!mallRuleConfigService.isFrozen(RULE_KEY)) {
            referralMapper.updateById(new TradeMemberReferralDO()
                    .setId(referral.getId())
                    .setFirstOrderId(order.getId())
                    .setFirstOrderPayPrice(order.getPayPrice() != null ? order.getPayPrice() : 0)
                    .setRemark(StrUtil.format("订单({})已支付，oq012 推荐规则未冻结确认，积分待确认暂不发放",
                            order.getId())));
            log.warn("[handleFirstOrderPaid][oq012 未冻结，推荐积分待确认 order({})]", order.getId());
            return;
        }

        Map<String, Object> policy = getPolicyMap();
        int minFirstOrderCent = getIntPolicy(policy, "minFirstOrderCent", DEFAULT_MIN_FIRST_ORDER_CENT);
        int rewardPoint = getIntPolicy(policy, "rewardPoint", DEFAULT_REWARD_POINT);
        int payPrice = order.getPayPrice() != null ? order.getPayPrice() : 0;

        if (payPrice < minFirstOrderCent) {
            // 未达有效首购门槛，不发奖并记录真实原因
            referralMapper.updateById(new TradeMemberReferralDO()
                    .setId(referral.getId())
                    .setRemark(StrUtil.format("订单({})实付{}分，未达有效首购门槛{}分，暂不发放积分",
                            order.getId(), payPrice, minFirstOrderCent)));
            return;
        }

        // 原子状态流转 BOUND_WAIT_FIRST_ORDER -> REWARDED，防并发重复发奖
        TradeMemberReferralDO updateObj = new TradeMemberReferralDO()
                .setStatus(TradeMemberReferralStatusEnum.REWARDED.getStatus())
                .setFirstOrderId(order.getId())
                .setFirstOrderPayPrice(payPrice)
                .setRewardPoint(rewardPoint)
                .setRewardTime(LocalDateTime.now())
                .setRuleVersion(getRuleVersion())
                .setRemark(StrUtil.format("有效首购订单({})达成，已发放{}积分", order.getId(), rewardPoint));
        int updated = referralMapper.updateByIdAndStatus(
                referral.getId(), TradeMemberReferralStatusEnum.BOUND_WAIT_FIRST_ORDER.getStatus(), updateObj);
        if (updated == 0) {
            return;
        }

        if (rewardPoint > 0) {
            String bizId = "referral:first:" + referral.getInviteeUserId();
            memberPointApi.addPointIdempotent(referral.getReferrerUserId(), rewardPoint,
                    MemberPointBizTypeEnum.REFERRAL_FIRST_ORDER.getType(), bizId);
            log.info("[handleFirstOrderPaid][发放单层推荐首购积分 referrer({}) invitee({}) orderId({}) point({})]",
                    referral.getReferrerUserId(), referral.getInviteeUserId(), order.getId(), rewardPoint);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAfterSaleRefund(AfterSaleRefundContext context) {
        if (context == null || context.getOrder() == null) {
            return;
        }
        TradeOrderDO order = context.getOrder();
        TradeMemberReferralDO referral = referralMapper.selectByFirstOrderId(order.getId());
        if (referral == null || !TradeMemberReferralStatusEnum.REWARDED.getStatus().equals(referral.getStatus())) {
            return;
        }

        Map<String, Object> policy = getPolicyMap();
        int minFirstOrderCent = getIntPolicy(policy, "minFirstOrderCent", DEFAULT_MIN_FIRST_ORDER_CENT);
        boolean deductOnFullRefund = getBoolPolicy(policy, "deductOnFullRefund", true);
        boolean recheckOnPartialRefund = getBoolPolicy(policy, "recheckOnPartialRefund", true);

        boolean shouldRevoke = false;
        String revokeReason;
        if (context.isFullRefund()) {
            shouldRevoke = deductOnFullRefund;
            revokeReason = StrUtil.format("首购订单({})整单退款完成，扣回推荐积分{}", order.getId(), referral.getRewardPoint());
        } else {
            int payPrice = order.getPayPrice() != null ? order.getPayPrice() : 0;
            int refunded = order.getRefundPrice() != null ? order.getRefundPrice() :
                    (context.getRefundPrice() != null ? context.getRefundPrice() : 0);
            int remainPayPrice = Math.max(0, payPrice - refunded);
            if (recheckOnPartialRefund && remainPayPrice < minFirstOrderCent) {
                shouldRevoke = true;
                revokeReason = StrUtil.format("首购订单({})部分退款后剩余有效金额{}分低于门槛{}分，扣回推荐积分{}",
                        order.getId(), remainPayPrice, minFirstOrderCent, referral.getRewardPoint());
            } else {
                revokeReason = StrUtil.format("首购订单({})部分退款后剩余金额{}分仍满足门槛{}分，保留推荐积分",
                        order.getId(), remainPayPrice, minFirstOrderCent);
                referralMapper.updateById(new TradeMemberReferralDO()
                        .setId(referral.getId())
                        .setRemark(revokeReason));
                return;
            }
        }

        if (!shouldRevoke) {
            return;
        }
        revokeRewardOnce(referral, revokeReason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaidOrderCanceled(TradeOrderDO order) {
        if (order == null || !Boolean.TRUE.equals(order.getPayStatus())) {
            return;
        }
        TradeMemberReferralDO referral = referralMapper.selectByFirstOrderId(order.getId());
        if (referral == null || !TradeMemberReferralStatusEnum.REWARDED.getStatus().equals(referral.getStatus())) {
            return;
        }
        revokeRewardOnce(referral, StrUtil.format("首购订单({})已取消，扣回推荐积分{}", order.getId(), referral.getRewardPoint()));
    }

    private void revokeRewardOnce(TradeMemberReferralDO referral, String reason) {
        TradeMemberReferralDO updateObj = new TradeMemberReferralDO()
                .setStatus(TradeMemberReferralStatusEnum.REVOKED.getStatus())
                .setRevokeTime(LocalDateTime.now())
                .setRemark(reason);
        int updated = referralMapper.updateByIdAndStatus(
                referral.getId(), TradeMemberReferralStatusEnum.REWARDED.getStatus(), updateObj);
        if (updated == 0) {
            return;
        }
        Integer rewardPoint = referral.getRewardPoint();
        if (rewardPoint != null && rewardPoint > 0) {
            String bizId = "referral:revoke:" + referral.getInviteeUserId();
            memberPointApi.reducePointIdempotent(referral.getReferrerUserId(), rewardPoint,
                    MemberPointBizTypeEnum.REFERRAL_FIRST_ORDER_CANCEL.getType(), bizId);
            log.info("[revokeRewardOnce][扣回单层推荐首购积分 referrer({}) invitee({}) point({})]",
                    referral.getReferrerUserId(), referral.getInviteeUserId(), rewardPoint);
        }
    }

    @Override
    public PageResult<TradeReferralRespVO> getAdminReferralPage(TradeReferralPageReqVO reqVO) {
        PageResult<TradeMemberReferralDO> pageResult = referralMapper.selectAdminPage(reqVO);
        return new PageResult<>(convertAdminList(pageResult.getList()), pageResult.getTotal());
    }

    @Override
    public TradeReferralRespVO getAdminReferral(Long id) {
        TradeMemberReferralDO referral = referralMapper.selectById(id);
        if (referral == null) {
            throw exception(REFERRAL_NOT_EXISTS);
        }
        return convertAdminList(Collections.singletonList(referral)).get(0);
    }

    @Override
    public List<TradeReferralRespVO> getAdminReferralExportList(TradeReferralPageReqVO reqVO) {
        List<TradeMemberReferralDO> list = referralMapper.selectAdminList(reqVO);
        return convertAdminList(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rebindReferral(TradeReferralRebindReqVO reqVO, String operator) {
        TradeMemberReferralDO referral = referralMapper.selectById(reqVO.getId());
        if (referral == null) {
            throw exception(REFERRAL_NOT_EXISTS);
        }
        if (Objects.equals(reqVO.getNewReferrerUserId(), referral.getInviteeUserId())) {
            throw exception(REFERRAL_SELF_NOT_ALLOWED);
        }
        MemberUserRespDTO newReferrer = memberUserApi.getUser(reqVO.getNewReferrerUserId());
        if (newReferrer == null) {
            throw exception(REFERRAL_ENTRY_CODE_INVALID);
        }

        // 记录完整改绑审计，不静默篡改历史事实
        TradeMemberReferralAuditDO audit = TradeMemberReferralAuditDO.builder()
                .referralId(referral.getId())
                .inviteeUserId(referral.getInviteeUserId())
                .oldReferrerUserId(referral.getReferrerUserId())
                .newReferrerUserId(reqVO.getNewReferrerUserId())
                .oldStatus(referral.getStatus())
                .newStatus(referral.getStatus())
                .reason(reqVO.getReason())
                .operator(StrUtil.blankToDefault(operator, "admin"))
                .build();
        auditMapper.insert(audit);

        // 更新推荐关系归属并留痕备注
        referralMapper.updateById(new TradeMemberReferralDO()
                .setId(referral.getId())
                .setReferrerUserId(reqVO.getNewReferrerUserId())
                .setEntryCode(buildEntryCode(reqVO.getNewReferrerUserId()))
                .setRemark(StrUtil.format("管理员({})异常改绑：原推荐人{} -> 新推荐人{}，原因：{}",
                        audit.getOperator(), referral.getReferrerUserId(), reqVO.getNewReferrerUserId(), reqVO.getReason())));
    }

    @Override
    public PageResult<TradeReferralAuditRespVO> getAdminAuditPage(TradeReferralAuditPageReqVO reqVO) {
        PageResult<TradeMemberReferralAuditDO> pageResult = auditMapper.selectPage(reqVO);
        return BeanUtils.toBean(pageResult, TradeReferralAuditRespVO.class);
    }

    private List<TradeReferralRespVO> convertAdminList(List<TradeMemberReferralDO> list) {
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        Set<Long> userIds = new HashSet<>();
        for (TradeMemberReferralDO item : list) {
            if (item.getReferrerUserId() != null) {
                userIds.add(item.getReferrerUserId());
            }
            if (item.getInviteeUserId() != null) {
                userIds.add(item.getInviteeUserId());
            }
        }
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);
        return list.stream().map(item -> {
            TradeReferralRespVO vo = BeanUtils.toBean(item, TradeReferralRespVO.class);
            vo.setStatusName(TradeMemberReferralStatusEnum.getNameByStatus(item.getStatus()));
            MemberUserRespDTO referrer = userMap.get(item.getReferrerUserId());
            MemberUserRespDTO invitee = userMap.get(item.getInviteeUserId());
            vo.setReferrerNickname(referrer != null ? referrer.getNickname() : "");
            vo.setInviteeNickname(invitee != null ? invitee.getNickname() : "");
            return vo;
        }).toList();
    }

    private String buildEntryCode(Long userId) {
        return ENTRY_PREFIX + userId;
    }

    private Long parseReferrerUserId(String entryCode) {
        String normalized = StrUtil.trimToEmpty(entryCode).toUpperCase(Locale.ROOT);
        if (normalized.startsWith(ENTRY_PREFIX)) {
            normalized = normalized.substring(ENTRY_PREFIX.length());
        }
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String maskNickname(String nickname) {
        if (StrUtil.isBlank(nickname)) {
            return "新客会员";
        }
        if (nickname.length() <= 1) {
            return nickname + "*";
        }
        return nickname.charAt(0) + "**";
    }

    private Map<String, Object> getPolicyMap() {
        try {
            Map<String, Object> map = mallRuleConfigService.getRuleMap(RULE_KEY);
            return map != null ? map : Collections.emptyMap();
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    @Override
    public int reprocessPendingRewards() {
        if (!mallRuleConfigService.isFrozen(RULE_KEY)) {
            log.warn("[reprocessPendingRewards][oq012 规则尚未冻结，跳过补发]");
            return 0;
        }
        List<TradeMemberReferralDO> pendingList = referralMapper.selectList(
                new LambdaQueryWrapperX<TradeMemberReferralDO>()
                        .eq(TradeMemberReferralDO::getStatus,
                                TradeMemberReferralStatusEnum.BOUND_WAIT_FIRST_ORDER.getStatus())
                        .isNotNull(TradeMemberReferralDO::getFirstOrderId));
        int count = 0;
        for (TradeMemberReferralDO item : pendingList) {
            TradeOrderDO order = tradeOrderMapper.selectById(item.getFirstOrderId());
            if (order == null || !Boolean.TRUE.equals(order.getPayStatus())) {
                continue;
            }
            if (order.getRefundStatus() != null && order.getRefundStatus() > 0) {
                continue;
            }
            handleFirstOrderPaid(order);
            TradeMemberReferralDO refreshed = referralMapper.selectById(item.getId());
            if (refreshed != null && TradeMemberReferralStatusEnum.REWARDED.getStatus().equals(refreshed.getStatus())) {
                count++;
            }
        }
        log.info("[reprocessPendingRewards][补发完成 count({}) totalPending({})]", count, pendingList.size());
        return count;
    }

    private int getRuleVersion() {
        try {
            MallRuleConfigDO config = mallRuleConfigService.getByKey(RULE_KEY);
            return config != null && config.getVersion() != null ? config.getVersion() : 1;
        } catch (Exception e) {
            return 1;
        }
    }

    private int getIntPolicy(Map<String, Object> policy, String key, int defaultValue) {
        Object val = policy.get(key);
        return val != null ? Convert.toInt(val, defaultValue) : defaultValue;
    }

    private boolean getBoolPolicy(Map<String, Object> policy, String key, boolean defaultValue) {
        Object val = policy.get(key);
        return val != null ? Convert.toBool(val, defaultValue) : defaultValue;
    }

}
