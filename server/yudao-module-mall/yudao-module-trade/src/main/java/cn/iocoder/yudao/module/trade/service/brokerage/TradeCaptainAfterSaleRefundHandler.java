package cn.iocoder.yudao.module.trade.service.brokerage;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.BrokerageRecordDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.brokerage.BrokerageUserDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import cn.iocoder.yudao.module.trade.dal.mysql.brokerage.BrokerageRecordMapper;
import cn.iocoder.yudao.module.trade.enums.brokerage.BrokerageRecordBizTypeEnum;
import cn.iocoder.yudao.module.trade.enums.brokerage.BrokerageRecordStatusEnum;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.AfterSaleRefundContext;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.TradeAfterSaleRefundHandler;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 团长单层佣金售后退款冲回处理器（FR-081，实现 Wave 0 TradeAfterSaleRefundHandler）
 * <p>
 * 整单或部分退款时按退款比例幂等冲回团长佣金，绝不把未退部分错误全部取消，
 * 并基于 {@link AfterSaleRefundContext#getIdempotentKey()} 保证重复通知仅冲回一次。
 */
@Component
@Slf4j
public class TradeCaptainAfterSaleRefundHandler implements TradeAfterSaleRefundHandler {

    @Resource
    private BrokerageRecordMapper brokerageRecordMapper;
    @Resource
    private BrokerageUserService brokerageUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onAfterSaleRefundSuccess(AfterSaleRefundContext context) {
        if (context == null || context.getOrder() == null || context.getOrderItem() == null) {
            return;
        }
        TradeOrderDO order = context.getOrder();
        TradeOrderItemDO orderItem = context.getOrderItem();
        if (order.getBrokerageUserId() == null) {
            return;
        }
        String idempotentKey = StrUtil.blankToDefault(context.getIdempotentKey(),
                "afterSale:" + (context.getAfterSale() != null ? context.getAfterSale().getId() : "0")
                        + ":refund:" + context.getPayRefundId());

        // 1. 幂等校验：同一个售后退款事件只冲回一次
        List<BrokerageRecordDO> existingReversals = brokerageRecordMapper.selectListByBizTypeAndBizId(
                BrokerageRecordBizTypeEnum.ORDER.getType(), idempotentKey);
        if (CollUtil.isNotEmpty(existingReversals)) {
            log.info("[onAfterSaleRefundSuccess][已执行过佣金冲回，幂等跳过 idempotentKey({})]", idempotentKey);
            return;
        }

        // 2. 查找该订单项原始正向单层团长佣金记录
        List<BrokerageRecordDO> originRecords = brokerageRecordMapper.selectListByBizTypeAndBizId(
                BrokerageRecordBizTypeEnum.ORDER.getType(), String.valueOf(orderItem.getId()));
        if (CollUtil.isEmpty(originRecords)) {
            return;
        }

        int refundPrice = context.getRefundPrice() != null ? context.getRefundPrice() : 0;
        int itemPayPrice = orderItem.getPayPrice() != null ? orderItem.getPayPrice() : 0;
        if (refundPrice <= 0 || itemPayPrice <= 0) {
            return;
        }

        for (BrokerageRecordDO origin : originRecords) {
            // 只处理正向且未取消的单层团长佣金记录
            if (origin.getPrice() == null || origin.getPrice() <= 0
                    || BrokerageRecordStatusEnum.CANCEL.getStatus().equals(origin.getStatus())) {
                continue;
            }
            int reversalPrice;
            boolean itemFullRefund = context.isFullRefund() || refundPrice >= itemPayPrice;
            if (itemFullRefund) {
                reversalPrice = origin.getPrice();
            } else {
                // 部分退款按退款比例精确冲回，不把未退部分错误全冲
                reversalPrice = (int) Math.floor((long) origin.getPrice() * refundPrice / (double) itemPayPrice);
                reversalPrice = Math.min(reversalPrice, origin.getPrice());
            }
            if (reversalPrice <= 0) {
                continue;
            }

            // 3. 扣减团长冻结佣金或可用佣金，并记录负向冲回流水
            BrokerageUserDO captain = brokerageUserService.getBrokerageUser(origin.getUserId());
            int currentTotal = captain != null && captain.getBrokeragePrice() != null ? captain.getBrokeragePrice() : 0;
            if (BrokerageRecordStatusEnum.WAIT_SETTLEMENT.getStatus().equals(origin.getStatus())) {
                brokerageUserService.updateUserFrozenPrice(origin.getUserId(), -reversalPrice);
                if (itemFullRefund) {
                    brokerageRecordMapper.updateByIdAndStatus(origin.getId(), origin.getStatus(),
                            new BrokerageRecordDO().setStatus(BrokerageRecordStatusEnum.CANCEL.getStatus()));
                }
            } else if (BrokerageRecordStatusEnum.SETTLEMENT.getStatus().equals(origin.getStatus())) {
                brokerageUserService.updateUserPrice(origin.getUserId(), -reversalPrice);
                currentTotal = Math.max(0, currentTotal - reversalPrice);
            }

            BrokerageRecordDO reversalRecord = BrokerageRecordDO.builder()
                    .userId(origin.getUserId())
                    .bizId(idempotentKey)
                    .bizType(BrokerageRecordBizTypeEnum.ORDER.getType())
                    .title(itemFullRefund ? "售后整单退款冲回佣金" : "售后部分退款按比例冲回佣金")
                    .price(-reversalPrice)
                    .totalPrice(currentTotal)
                    .description(StrUtil.format("订单({})售后退款{}分（原项实付{}分），冲回团长佣金{}分",
                            order.getId(), refundPrice, itemPayPrice, reversalPrice))
                    .status(BrokerageRecordStatusEnum.SETTLEMENT.getStatus())
                    .frozenDays(0)
                    .sourceUserId(order.getUserId())
                    .sourceUserLevel(1)
                    .build();
            brokerageRecordMapper.insert(reversalRecord);
            log.info("[onAfterSaleRefundSuccess][团长佣金冲回成功 captain({}) orderId({}) reversalPrice({}) idempotentKey({})]",
                    origin.getUserId(), order.getId(), reversalPrice, idempotentKey);
        }
    }

}
