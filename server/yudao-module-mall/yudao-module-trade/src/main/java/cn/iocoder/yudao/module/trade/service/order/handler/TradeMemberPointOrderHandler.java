package cn.iocoder.yudao.module.trade.service.order.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.module.member.api.level.MemberLevelApi;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.enums.MemberExperienceBizTypeEnum;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.member.service.point.MemberPointRecordService;
import cn.iocoder.yudao.module.trade.dal.dataobject.aftersale.AfterSaleDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import cn.iocoder.yudao.module.trade.service.aftersale.AfterSaleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.getSumValue;
import static cn.iocoder.yudao.module.trade.enums.ErrorCodeConstants.ORDER_CREATE_FAIL_INSUFFICIENT_USER_POINTS;

/**
 * 会员积分、等级的 {@link TradeOrderHandler} 实现类（V2 · 幂等与余额复核）
 * <p>
 * 售后退款的积分冲正（整单/部分退款、比例计算、差额台账）已统一收口至 Wave 0 扩展点
 * {@code TradePointAfterSaleRefundHandler}，避免与 {@link #afterCancelOrderItem} 双重冲正。
 *
 * @author owen
 */
@Slf4j
@Component
public class TradeMemberPointOrderHandler implements TradeOrderHandler {

    @Resource
    private MemberPointApi memberPointApi;
    @Resource
    private MemberPointRecordService memberPointRecordService;
    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private MemberLevelApi memberLevelApi;
    @Resource
    private AfterSaleService afterSaleService;

    @Override
    public void beforeOrderCreate(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        // FR-041：提交订单前复核最新可用积分余额，余额不足时拒绝并提示最新可用积分
        if (order.getUsePoint() != null && order.getUsePoint() > 0) {
            MemberUserRespDTO user = memberUserApi.getUser(order.getUserId());
            int latestPoint = user != null && user.getPoint() != null ? user.getPoint() : 0;
            if (latestPoint < order.getUsePoint()) {
                log.warn("[beforeOrderCreate][提交订单前复核积分不足] userId={} need={} latestAvailable={}",
                        order.getUserId(), order.getUsePoint(), latestPoint);
                throw exception(ORDER_CREATE_FAIL_INSUFFICIENT_USER_POINTS);
            }
        }
    }

    @Override
    public void afterOrderCreate(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        // 扣减用户积分（订单抵扣，幂等防重）
        reducePointIdempotent(order.getUserId(), order.getUsePoint(), MemberPointBizTypeEnum.ORDER_USE, order.getId());
    }

    @Override
    public void afterPayOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        // 增加用户积分（订单赠送，幂等防重 + 周期预算联动）
        addPointIdempotent(order.getUserId(), order.getGivePoint(), MemberPointBizTypeEnum.ORDER_GIVE, order.getId());

        // 增加用户经验
        memberLevelApi.addExperience(order.getUserId(), order.getPayPrice(),
                MemberExperienceBizTypeEnum.ORDER_GIVE.getType(), String.valueOf(order.getId()));
    }

    @Override
    public void afterCancelOrder(TradeOrderDO order, List<TradeOrderItemDO> orderItems) {
        // 售后的订单项已由 TradePointAfterSaleRefundHandler 冲正，此处仅处理未走售后的整单取消
        orderItems = filterOrderItemListByNoneAfterSale(orderItems);
        if (CollUtil.isEmpty(orderItems)) {
            return;
        }

        // 1. 退还本单使用积分（订单抵扣取消）
        Integer usePoint = getSumValue(orderItems, TradeOrderItemDO::getUsePoint, Integer::sum);
        addPointIdempotent(order.getUserId(), usePoint, MemberPointBizTypeEnum.ORDER_USE_CANCEL, order.getId());

        // 2. 未支付订单未发放过奖励积分，无需扣回
        if (!Boolean.TRUE.equals(order.getPayStatus())) {
            return;
        }

        // 3. 已支付取消：扣回本单获得积分（余额不足时扣至 0 并写入差额台账）
        Integer givePoint = getSumValue(orderItems, TradeOrderItemDO::getGivePoint, Integer::sum);
        if (givePoint != null && givePoint > 0) {
            memberPointRecordService.deductPointWithDeficitIdempotent(
                    order.getUserId(), givePoint, MemberPointBizTypeEnum.ORDER_GIVE_CANCEL,
                    String.valueOf(order.getId()), order.getId(), null, "订单取消扣回赠送积分");
        }

        // 扣减（回滚）用户经验
        int payPrice = ObjectUtil.defaultIfNull(order.getPayPrice(), 0)
                - ObjectUtil.defaultIfNull(order.getRefundPrice(), 0);
        if (payPrice > 0) {
            memberLevelApi.addExperience(order.getUserId(), payPrice,
                    MemberExperienceBizTypeEnum.ORDER_GIVE_CANCEL.getType(), String.valueOf(order.getId()));
        }
    }

    @Override
    public void afterCancelOrderItem(TradeOrderDO order, TradeOrderItemDO orderItem) {
        // 注意：售后退款对应的积分退回与奖励扣回已统一收口至 TradePointAfterSaleRefundHandler（Wave 0 扩展点），
        // 避免整单/部分退款时出现双重冲正。此处仅保留会员经验值回滚。
        if (orderItem.getAfterSaleId() != null) {
            AfterSaleDO afterSale = afterSaleService.getAfterSale(orderItem.getAfterSaleId());
            if (afterSale != null && afterSale.getRefundPrice() != null && afterSale.getRefundPrice() > 0) {
                memberLevelApi.reduceExperience(order.getUserId(), afterSale.getRefundPrice(),
                        MemberExperienceBizTypeEnum.ORDER_GIVE_CANCEL_ITEM.getType(), String.valueOf(orderItem.getId()));
            }
        }
    }

    protected void addPointIdempotent(Long userId, Integer point, MemberPointBizTypeEnum bizType, Long bizId) {
        if (point != null && point > 0) {
            memberPointApi.addPointIdempotent(userId, point, bizType.getType(), String.valueOf(bizId));
        }
    }

    protected void reducePointIdempotent(Long userId, Integer point, MemberPointBizTypeEnum bizType, Long bizId) {
        if (point != null && point > 0) {
            memberPointApi.reducePointIdempotent(userId, point, bizType.getType(), String.valueOf(bizId));
        }
    }

}
