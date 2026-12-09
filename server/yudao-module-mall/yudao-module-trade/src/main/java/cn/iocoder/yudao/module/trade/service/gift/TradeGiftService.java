package cn.iocoder.yudao.module.trade.service.gift;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftManualActionReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftClaimReqVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftInfoRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftRoleDetailRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftShareRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;

/**
 * 礼赠 Service 接口（V2 · FR-060 ~ FR-063）
 */
public interface TradeGiftService {

    /**
     * 获得礼赠信息（收礼人免登录，隐私隔离）
     *
     * @param token 领取令牌
     * @return 礼赠信息
     */
    AppTradeGiftInfoRespVO getGiftInfo(String token);

    /**
     * 收礼人领取礼赠并填写收货地址（原子条件更新防并发冲突）
     *
     * @param reqVO       领取请求
     * @param loginUserId 当前登录收礼人编号（可为空，登录后传入以显式隔离收礼人身份）
     */
    void claimGift(AppTradeGiftClaimReqVO reqVO, Long loginUserId);

    /**
     * 兼容旧签名的领取方法
     */
    default void claimGift(AppTradeGiftClaimReqVO reqVO) {
        claimGift(reqVO, null);
    }

    /**
     * 获得礼赠分享信息（下单人/送礼人）
     *
     * @param orderId 订单编号
     * @param userId  送礼人用户编号
     * @return 分享信息
     */
    AppTradeGiftShareRespVO getGiftShareInfo(Long orderId, Long userId);

    /**
     * 礼赠双方视角状态详情（FR-062）
     * <p>
     * 按当前登录用户判断是送礼人（PAYER）还是收礼人（RECEIVER），无关第三人抛出 GIFT_NO_VIEW_PERMISSION。
     *
     * @param orderId     订单编号（与 token 二选一）
     * @param token       礼物分享令牌（与 orderId 二选一）
     * @param loginUserId 当前登录会员编号
     * @return 对应角色视角状态详情
     */
    AppTradeGiftRoleDetailRespVO getGiftDetailByRole(Long orderId, String token, Long loginUserId);

    /**
     * 处理超时未领取的礼赠订单：原子抢占终态并自动取消发起退款
     *
     * @return 处理的订单数量
     */
    int timeoutGiftOrders();

    /**
     * 后台分页查询礼赠记录（支持送礼人/收礼人双维度查询）
     */
    PageResult<TradeGiftRespVO> getGiftPage(TradeGiftPageReqVO reqVO);

    /**
     * 后台授权手工触发单笔礼赠超时处理（留审计日志）
     */
    boolean manualTimeoutGift(TradeGiftManualActionReqVO reqVO, Long operatorId);

    /**
     * 后台授权手工取消单笔礼赠订单（留审计日志）
     */
    boolean manualCancelGift(TradeGiftManualActionReqVO reqVO, Long operatorId);

    // ========== 生命周期钩子（供 Handler 调用） ==========

    /**
     * 礼赠订单创建后初始化记录
     */
    void onGiftOrderCreated(TradeOrderDO order);

    /**
     * 礼赠订单支付成功后激活待领取态、计算截止时间并按 OQ-011 规则适配礼赠积分
     */
    void onGiftOrderPaid(TradeOrderDO order);

    /**
     * 礼赠订单取消后同步终态并扣回已发礼赠积分
     */
    void onGiftOrderCanceled(TradeOrderDO order, String reason);

    /**
     * 礼赠订单退款成功后同步终态为 REFUNDED 并幂等扣回已发礼赠积分
     */
    void onGiftOrderRefunded(TradeOrderDO order, String idempotentKey);

}
