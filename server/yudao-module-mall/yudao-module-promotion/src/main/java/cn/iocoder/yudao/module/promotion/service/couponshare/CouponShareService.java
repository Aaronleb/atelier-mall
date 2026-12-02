package cn.iocoder.yudao.module.promotion.service.couponshare;

import cn.iocoder.yudao.module.promotion.dal.dataobject.coupon.CouponShareDO;

import java.util.Map;

/**
 * 优惠券分享领取 Service 接口（A11）
 */
public interface CouponShareService {

    /**
     * 创建分享链接
     */
    Map<String, Object> createShare(Long userId, Long templateId);

    /**
     * 查询分享详情（免登录）
     */
    Map<String, Object> getShare(String token);

    /**
     * 领取分享的优惠券
     */
    void receive(Long userId, String token);

}
