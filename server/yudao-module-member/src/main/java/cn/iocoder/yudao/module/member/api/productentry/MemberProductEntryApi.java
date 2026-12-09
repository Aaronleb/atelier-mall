package cn.iocoder.yudao.module.member.api.productentry;

import java.util.Collection;

/**
 * 商品专属入口 API（供订单支付后自动归因）
 */
public interface MemberProductEntryApi {

    /**
     * 订单支付成功后，按订单商品匹配用户最近一次商品入口访问并记录 ORDER_PAID 事实。
     *
     * @param userId   会员编号
     * @param orderId  订单编号
     * @param payPrice 订单实付金额（分）
     * @param spuIds   订单商品 SPU 编号集合
     */
    void recordOrderPaid(Long userId, Long orderId, Integer payPrice, Collection<Long> spuIds);

}
