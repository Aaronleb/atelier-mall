package cn.iocoder.yudao.module.trade.service.gift;

import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftClaimReqVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftInfoRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftShareRespVO;

/**
 * 礼赠 Service 接口
 */
public interface TradeGiftService {

    /**
     * 获得礼赠信息（收礼人免登录）
     *
     * @param token 领取令牌
     * @return 礼赠信息
     */
    AppTradeGiftInfoRespVO getGiftInfo(String token);

    /**
     * 收礼人领取礼赠并填写收货地址
     *
     * @param reqVO 领取请求
     */
    void claimGift(AppTradeGiftClaimReqVO reqVO);

    /**
     * 获得礼赠分享信息（下单人）
     *
     * @param orderId 订单编号
     * @param userId  用户编号
     * @return 分享信息
     */
    AppTradeGiftShareRespVO getGiftShareInfo(Long orderId, Long userId);

    /**
     * 处理超时未领取的礼赠订单：自动取消并发起退款
     *
     * @return 处理的订单数量
     */
    int timeoutGiftOrders();

}
