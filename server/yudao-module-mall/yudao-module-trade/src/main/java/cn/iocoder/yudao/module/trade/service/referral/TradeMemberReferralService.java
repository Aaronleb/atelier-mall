package cn.iocoder.yudao.module.trade.service.referral;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.referral.vo.*;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralBindReqVO;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralEntryRespVO;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralRecordRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.referral.TradeMemberReferralDO;
import cn.iocoder.yudao.module.trade.service.aftersale.handler.AfterSaleRefundContext;

import java.util.List;

/**
 * 普通会员单层积分推荐 Service 接口（FR-070 ~ FR-072）
 */
public interface TradeMemberReferralService {

    /**
     * 获取当前会员的个人推荐入口信息（仅返回积分规则与状态，无现金佣金/团队）
     */
    AppTradeReferralEntryRespVO getMyEntry(Long userId);

    /**
     * 查询当前会员的单层推荐记录分页
     */
    PageResult<AppTradeReferralRecordRespVO> getAppReferralPage(Long referrerUserId, PageParam pageParam);

    /**
     * 建立单层推荐关系（拦截自我推荐、非新客、重复绑定）
     */
    TradeMemberReferralDO bindReferral(Long inviteeUserId, AppTradeReferralBindReqVO reqVO);

    /**
     * 暂存待绑定的推荐入口码（供注册前点击入口、注册后监听 MemberRegisteredEvent 自动补绑）
     */
    void cachePendingReferral(String mobile, String entryCode);

    /**
     * 会员注册完成后尝试补绑推荐关系
     */
    void tryAutoBindOnRegister(Long userId, String mobile);

    /**
     * 被推荐人订单支付成功时检查是否达成有效首购并发放单次积分
     */
    void handleFirstOrderPaid(TradeOrderDO order);

    /**
     * 订单取消或售后退款时检查是否需要扣回单次推荐积分
     */
    void handleAfterSaleRefund(AfterSaleRefundContext context);

    /**
     * 支付订单整单取消时的推荐积分扣回
     */
    void handlePaidOrderCanceled(TradeOrderDO order);

    // ========== 管理后台能力 ==========

    PageResult<TradeReferralRespVO> getAdminReferralPage(TradeReferralPageReqVO reqVO);

    TradeReferralRespVO getAdminReferral(Long id);

    List<TradeReferralRespVO> getAdminReferralExportList(TradeReferralPageReqVO reqVO);

    void rebindReferral(TradeReferralRebindReqVO reqVO, String operator);

    /**
     * 补发因 oq012 规则未冻结而挂起的推荐首单奖励（需 oq012 已冻结后由管理员触发）
     *
     * @return 成功补发的推荐记录数量
     */
    int reprocessPendingRewards();

    PageResult<TradeReferralAuditRespVO> getAdminAuditPage(TradeReferralAuditPageReqVO reqVO);

}
