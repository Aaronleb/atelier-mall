package cn.iocoder.yudao.module.trade.service.gift;

import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.AfterSaleRefundContext;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.TradeAfterSaleRefundHandler;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 礼赠订单售后退款成功处理器（实现 Wave 0 冻结契约 {@link TradeAfterSaleRefundHandler}）
 * <p>
 * 当礼赠订单取消或超时退款成功时：
 * 1. 更新 trade_gift_record 终态为 REFUNDED；
 * 2. 对已发放的礼赠积分调用 MemberPointApi.reducePointIdempotent(GIFT_GIVE_CANCEL) 幂等扣回一次。
 */
@Component
@Slf4j
public class TradeGiftAfterSaleRefundHandler implements TradeAfterSaleRefundHandler {

    @Resource
    private TradeGiftService tradeGiftService;

    @Override
    public void onAfterSaleRefundSuccess(AfterSaleRefundContext context) {
        if (context == null || context.getOrder() == null) {
            return;
        }
        TradeOrderDO order = context.getOrder();
        if (!Boolean.TRUE.equals(order.getGiftFlag())) {
            return;
        }
        log.info("[onAfterSaleRefundSuccess][礼赠订单({}) 退款成功，触发终态更新与积分冲正，idempotentKey={}]",
                order.getId(), context.getIdempotentKey());
        tradeGiftService.onGiftOrderRefunded(order, context.getIdempotentKey());
    }

}
