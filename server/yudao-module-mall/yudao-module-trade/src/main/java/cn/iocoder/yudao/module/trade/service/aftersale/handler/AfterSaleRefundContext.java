package cn.iocoder.yudao.module.trade.service.aftersale.handler;

import cn.iocoder.yudao.module.trade.dal.dataobject.aftersale.AfterSaleDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import lombok.Builder;
import lombok.Data;

/**
 * 售后退款成功回调上下文（Wave 0 冻结契约）
 * <p>
 * 为什么需要统一上下文：模块 06（积分冲正）、模块 07（礼赠退款积分）、模块 08（普通推荐扣回）、
 * 模块 09（团长佣金冲回）均需在退款成功后执行幂等联动，通过统一上下文传递退款事实与幂等键，
 * 避免各泳道直接修改 AfterSaleServiceImpl 主流程。
 */
@Data
@Builder
public class AfterSaleRefundContext {

    /**
     * 所属交易订单
     */
    private TradeOrderDO order;

    /**
     * 关联订单项（部分退款时指向具体项）
     */
    private TradeOrderItemDO orderItem;

    /**
     * 售后单
     */
    private AfterSaleDO afterSale;

    /**
     * 支付模块退款单编号
     */
    private Long payRefundId;

    /**
     * 本次退款金额（分）
     */
    private Integer refundPrice;

    /**
     * 是否整单已全额退款完成
     */
    private boolean fullRefund;

    /**
     * 幂等键：形如 "afterSale:{afterSaleId}:refund:{payRefundId}"
     */
    private String idempotentKey;

}
