package cn.iocoder.yudao.module.trade.service.aftersale.handler;

import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.member.service.point.MemberPointRecordService;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import cn.iocoder.yudao.module.trade.dal.dataobject.aftersale.AfterSaleDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 售后退款成功积分冲正处理器（V2 · FR-052）
 * <p>
 * 实现 Wave 0 冻结的 {@link TradeAfterSaleRefundHandler} 扩展点：
 * <ol>
 *     <li>严格区分「本单使用积分的退回」与「本单获得积分的扣回」，分别计算、分别落流水；</li>
 *     <li>按 {@code oq009.point.refund_policy} 处理部分退款按退款金额比例计算；</li>
 *     <li>基于 {@link AfterSaleRefundContext#getIdempotentKey()} 保障重复退款回调仅冲正一次；</li>
 *     <li>若应扣回积分超过当前可用余额，扣至 0 并在 {@code member_point_deficit_log} 记录待补扣差额，
 *         绝不静默产生无法解释的对账差额。</li>
 * </ol>
 */
@Slf4j
@Component
public class TradePointAfterSaleRefundHandler implements TradeAfterSaleRefundHandler {

    private static final String RULE_KEY_REFUND_POLICY = "oq009.point.refund_policy";

    @Resource
    private MallRuleConfigService mallRuleConfigService;

    @Resource
    private MemberPointApi memberPointApi;

    @Resource
    private MemberPointRecordService memberPointRecordService;

    @Override
    public void onAfterSaleRefundSuccess(AfterSaleRefundContext context) {
        if (context == null || context.getOrder() == null || context.getOrderItem() == null) {
            return;
        }
        TradeOrderDO order = context.getOrder();
        TradeOrderItemDO orderItem = context.getOrderItem();
        AfterSaleDO afterSale = context.getAfterSale();
        String idempotentKey = context.getIdempotentKey();
        if (idempotentKey == null) {
            idempotentKey = "afterSale:" + (afterSale != null ? afterSale.getId() : orderItem.getId())
                    + ":refund:" + context.getPayRefundId();
        }

        Map<String, Object> policy = mallRuleConfigService.getRuleMap(RULE_KEY_REFUND_POLICY);
        boolean returnOrderUse = resolveBoolean(policy, "returnOrderUseOnRefund", true);
        boolean deductOrderGive = resolveBoolean(policy, "deductOrderGiveOnRefund", true);

        int itemPayPrice = ObjectUtil.defaultIfNull(orderItem.getPayPrice(), 0);
        int refundPrice = ObjectUtil.defaultIfNull(context.getRefundPrice(), 0);
        boolean isItemFullRefund = context.isFullRefund()
                || itemPayPrice <= 0
                || refundPrice >= itemPayPrice;

        // 1. 本单使用积分的退回（退还用户自有抵扣积分）
        int itemUsePoint = ObjectUtil.defaultIfNull(orderItem.getUsePoint(), 0);
        if (returnOrderUse && itemUsePoint > 0) {
            int returnPoint = isItemFullRefund
                    ? itemUsePoint
                    : calcProportionalPoint(itemUsePoint, refundPrice, itemPayPrice);
            if (returnPoint > 0) {
                MemberPointBizTypeEnum useBizType = isItemFullRefund
                        ? MemberPointBizTypeEnum.ORDER_USE_CANCEL_ITEM
                        : MemberPointBizTypeEnum.ORDER_USE_PARTIAL_REFUND_RETURN;
                String useBizId = idempotentKey + ":use_return";
                boolean returned = memberPointApi.addPointIdempotent(
                        order.getUserId(), returnPoint, useBizType.getType(), useBizId);
                log.info("[onAfterSaleRefundSuccess][使用积分退回] orderId={} afterSaleId={} full={} point={} applied={}",
                        order.getId(), afterSale != null ? afterSale.getId() : null, isItemFullRefund, returnPoint, returned);
            }
        }

        // 2. 本单获得积分的扣回（余额不足时扣至 0 并写入 member_point_deficit_log）
        int itemGivePoint = ObjectUtil.defaultIfNull(orderItem.getGivePoint(), 0);
        if (deductOrderGive && itemGivePoint > 0) {
            int deductPoint = isItemFullRefund
                    ? itemGivePoint
                    : calcProportionalPoint(itemGivePoint, refundPrice, itemPayPrice);
            if (deductPoint > 0) {
                MemberPointBizTypeEnum giveBizType = isItemFullRefund
                        ? MemberPointBizTypeEnum.ORDER_GIVE_CANCEL_ITEM
                        : MemberPointBizTypeEnum.ORDER_GIVE_PARTIAL_REFUND_DEDUCT;
                String giveBizId = idempotentKey + ":give_deduct";
                int actualDeduct = memberPointRecordService.deductPointWithDeficitIdempotent(
                        order.getUserId(),
                        deductPoint,
                        giveBizType,
                        giveBizId,
                        order.getId(),
                        afterSale != null ? afterSale.getId() : null,
                        isItemFullRefund ? "售后整项退款扣回赠送积分" : "售后部分退款按比例扣回赠送积分");
                log.info("[onAfterSaleRefundSuccess][奖励积分扣回] orderId={} afterSaleId={} full={} expected={} actual={}",
                        order.getId(), afterSale != null ? afterSale.getId() : null, isItemFullRefund, deductPoint, actualDeduct);
            }
        }
    }

    /**
     * 按退款金额占订单项实付金额的比例向下取整计算冲正积分
     */
    private int calcProportionalPoint(int totalItemPoint, int refundPrice, int itemPayPrice) {
        if (totalItemPoint <= 0 || refundPrice <= 0 || itemPayPrice <= 0) {
            return 0;
        }
        long calculated = ((long) totalItemPoint * refundPrice) / itemPayPrice;
        return (int) Math.min(totalItemPoint, Math.max(0L, calculated));
    }

    private boolean resolveBoolean(Map<String, Object> map, String key, boolean defaultVal) {
        if (map == null || !map.containsKey(key)) {
            return defaultVal;
        }
        Object val = map.get(key);
        if (val instanceof Boolean) {
            return (Boolean) val;
        }
        return Boolean.parseBoolean(String.valueOf(val));
    }

}
