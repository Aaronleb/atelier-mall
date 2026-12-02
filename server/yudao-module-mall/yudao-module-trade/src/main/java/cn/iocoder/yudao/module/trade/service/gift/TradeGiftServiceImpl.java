package cn.iocoder.yudao.module.trade.service.gift;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.service.order.TradeOrderUpdateService;
import org.springframework.beans.factory.annotation.Value;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftClaimReqVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftInfoRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftShareRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderItemDO;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderItemMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.getFirst;

/**
 * 礼赠 Service 实现类
 */
@Service
@Validated
@Slf4j
public class TradeGiftServiceImpl implements TradeGiftService {

    private static final Integer CLAIM_STATUS_WAIT = 0;
    private static final Integer CLAIM_STATUS_CLAIMED = 1;

    /**
     * 礼赠超时未领取天数（默认 7 天）
     */
    @Value("${yudao.trade.gift.claim-timeout-days:7}")
    private Integer claimTimeoutDays;

    @Resource
    private TradeOrderUpdateService tradeOrderUpdateService;
    @Resource
    private TradeOrderMapper tradeOrderMapper;
    @Resource
    private TradeOrderItemMapper tradeOrderItemMapper;

    @Override
    public AppTradeGiftInfoRespVO getGiftInfo(String token) {
        TradeOrderDO order = validateGiftOrder(token);
        AppTradeGiftInfoRespVO resp = new AppTradeGiftInfoRespVO();
        resp.setStatus(order.getGiftClaimStatus());
        resp.setGiftMessage(order.getGiftMessage());
        resp.setPayTime(order.getPayTime());
        resp.setBuyerName("品牌好友");
        resp.setReceiverName(maskName(order.getReceiverName()));
        List<TradeOrderItemDO> items = tradeOrderItemMapper.selectListByOrderId(order.getId());
        TradeOrderItemDO item = getFirst(items);
        if (item != null) {
            resp.setSpuName(item.getSpuName());
            resp.setPicUrl(item.getPicUrl());
            resp.setCount(item.getCount());
        }
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimGift(AppTradeGiftClaimReqVO reqVO) {
        TradeOrderDO order = validateGiftOrder(reqVO.getToken());
        if (!Boolean.TRUE.equals(order.getPayStatus())) {
            throw exception0(400, "礼物还未完成支付");
        }
        if (!CLAIM_STATUS_WAIT.equals(order.getGiftClaimStatus())) {
            throw exception0(400, "该礼物已被领取");
        }
        TradeOrderDO updateObj = new TradeOrderDO().setId(order.getId())
                .setReceiverName(reqVO.getReceiverName())
                .setReceiverMobile(reqVO.getReceiverMobile())
                .setReceiverAreaId(reqVO.getReceiverAreaId())
                .setReceiverDetailAddress(reqVO.getReceiverDetailAddress())
                .setGiftClaimStatus(CLAIM_STATUS_CLAIMED)
                .setGiftClaimTime(LocalDateTime.now());
        tradeOrderMapper.updateById(updateObj);
    }

    @Override
    public AppTradeGiftShareRespVO getGiftShareInfo(Long orderId, Long userId) {
        TradeOrderDO order = tradeOrderMapper.selectByIdAndUserId(orderId, userId);
        if (order == null) {
            throw exception0(400, "订单不存在");
        }
        if (!Boolean.TRUE.equals(order.getGiftFlag())) {
            throw exception0(400, "该订单不是礼赠订单");
        }
        AppTradeGiftShareRespVO resp = new AppTradeGiftShareRespVO();
        resp.setOrderId(order.getId());
        resp.setToken(order.getGiftClaimToken());
        resp.setGiftMessage(order.getGiftMessage());
        resp.setStatus(order.getGiftClaimStatus());
        return resp;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int timeoutGiftOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(claimTimeoutDays);
        List<TradeOrderDO> orders = tradeOrderMapper.selectList(new LambdaQueryWrapperX<TradeOrderDO>()
                .eq(TradeOrderDO::getGiftFlag, true)
                .eq(TradeOrderDO::getGiftClaimStatus, CLAIM_STATUS_WAIT)
                .eq(TradeOrderDO::getPayStatus, true)
                .lt(TradeOrderDO::getPayTime, deadline));
        if (orders.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (TradeOrderDO order : orders) {
            try {
                tradeOrderUpdateService.cancelGiftTimeoutOrder(order.getId());
                count++;
            } catch (Throwable e) {
                log.error("[timeoutGiftOrders][订单({}) 超时退款失败]", order.getId(), e);
            }
        }
        return count;
    }

    private TradeOrderDO validateGiftOrder(String token) {
        if (StrUtil.isBlank(token)) {
            throw exception0(400, "礼赠链接不正确");
        }
        TradeOrderDO order = tradeOrderMapper.selectByGiftClaimToken(token);
        if (order == null) {
            throw exception0(400, "礼赠链接已失效");
        }
        return order;
    }

    private String maskName(String name) {
        if (StrUtil.isBlank(name)) {
            return null;
        }
        if (name.length() <= 1) {
            return name;
        }
        return name.substring(0, 1) + "**";
    }

}
