package cn.iocoder.yudao.module.trade.service.gift;

import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import cn.iocoder.yudao.module.trade.service.order.handler.TradeOrderHandler;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 礼赠订单生命周期处理器（实现 Wave 0 共享扩展点 {@link TradeOrderHandler}）
 * <p>
 * 负责在礼赠订单创建、支付成功、取消时自动维护 trade_gift_record 状态与礼赠积分适配，
 * 避免修改 TradeOrderUpdateServiceImpl 主流程。
 */
@Component
public class TradeGiftOrderHandler implements TradeOrderHandler {

    @Resource
    @Lazy
    private TradeGiftService tradeGiftService;

    @Override
    public void afterOrderCreate(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        if (order != null && Boolean.TRUE.equals(order.getGiftFlag())) {
            tradeGiftService.onGiftOrderCreated(order);
        }
    }

    @Override
    public void afterPayOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        if (order != null && Boolean.TRUE.equals(order.getGiftFlag())) {
            tradeGiftService.onGiftOrderPaid(order);
        }
    }

    @Override
    public void afterCancelOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        if (order != null && Boolean.TRUE.equals(order.getGiftFlag())) {
            tradeGiftService.onGiftOrderCanceled(order, "订单取消联动礼赠状态");
        }
    }

}
