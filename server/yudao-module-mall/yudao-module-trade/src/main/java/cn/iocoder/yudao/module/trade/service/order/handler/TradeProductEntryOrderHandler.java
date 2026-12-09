package cn.iocoder.yudao.module.trade.service.order.handler;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.member.api.productentry.MemberProductEntryApi;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品专属入口订单归因（V2 FR-092）：支付成功后按订单商品自动写入 ORDER_PAID 事实。
 * <p>
 * 归因失败绝不阻断支付主流程。
 */
@Slf4j
@Component
public class TradeProductEntryOrderHandler implements TradeOrderHandler {

    @Resource
    private MemberProductEntryApi memberProductEntryApi;

    @Override
    public void afterPayOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        if (order == null || order.getUserId() == null || CollUtil.isEmpty(orderItems)) {
            return;
        }
        Set<Long> spuIds = orderItems.stream()
                .map(TradeOrderItemDO::getSpuId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        if (spuIds.isEmpty()) {
            return;
        }
        try {
            memberProductEntryApi.recordOrderPaid(order.getUserId(), order.getId(), order.getPayPrice(), spuIds);
        } catch (Exception ex) {
            log.warn("[afterPayOrder] 商品入口订单归因失败 orderId={} userId={}", order.getId(), order.getUserId(), ex);
        }
    }

}
