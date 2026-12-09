package cn.iocoder.yudao.module.trade.service.referral;

import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import cn.iocoder.yudao.module.trade.service.order.handler.TradeOrderHandler;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 普通会员单层推荐订单处理器（FR-071 / FR-072）
 * <p>
 * 被推荐人首笔支付订单达到 oq012.referral.policy 门槛时发放单次积分；
 * 支付订单被整单取消时扣回单次积分。
 */
@Component
public class TradeReferralOrderHandler implements TradeOrderHandler {

    @Resource
    private TradeMemberReferralService tradeMemberReferralService;

    @Override
    public void afterPayOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        tradeMemberReferralService.handleFirstOrderPaid(order);
    }

    @Override
    public void afterCancelOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        tradeMemberReferralService.handlePaidOrderCanceled(order);
    }

}
