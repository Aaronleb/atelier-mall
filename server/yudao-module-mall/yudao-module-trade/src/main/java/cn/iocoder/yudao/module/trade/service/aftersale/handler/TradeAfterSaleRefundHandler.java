package cn.iocoder.yudao.module.trade.service.aftersale.handler;

/**
 * 售后退款成功联动扩展点（Wave 0 冻结契约）
 * <p>
 * 各业务泳道（积分、礼赠、普通推荐、团长佣金）通过实现此接口并注册为 Spring Bean，
 * 在售后退款成功时解耦接收回调。实现类必须基于 {@link AfterSaleRefundContext#getIdempotentKey()}
 * 保障重复通知仅冲正一次。
 */
public interface TradeAfterSaleRefundHandler {

    /**
     * 售后退款成功后执行业务联动
     *
     * @param context 退款成功上下文（含订单、订单项、售后单、金额、是否整单退款及幂等键）
     */
    void onAfterSaleRefundSuccess(AfterSaleRefundContext context);

}
