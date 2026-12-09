package cn.iocoder.yudao.module.member.service.productentry;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.productentry.vo.*;
import cn.iocoder.yudao.module.member.controller.app.productentry.vo.AppProductEntryResolveRespVO;

/**
 * 商品专属链接/二维码推广入口 Service（V2 FR-091 ~ FR-092）
 */
public interface ProductEntryService {

    // ========== 管理后台 CRUD ==========

    PageResult<ProductEntryRespVO> getEntryPage(ProductEntryPageReqVO reqVO);

    ProductEntryRespVO getEntry(Long id);

    Long createEntry(ProductEntrySaveReqVO reqVO, Long operatorId);

    void updateEntry(ProductEntrySaveReqVO reqVO, Long operatorId);

    void updateEntryStatus(Long id, Integer status);

    void deleteEntry(Long id);

    // ========== 效果统计 ==========

    ProductEntryStatsRespVO getStats(ProductEntryStatsReqVO reqVO);

    /**
     * 记录注册或支付订单归因事件（供监听与业务回调）
     */
    void recordAttributionEvent(Long entryId, String channelCode, Long spuId, String eventType,
                                String visitorId, Long userId, Long orderId, Integer payPrice);

    /**
     * 会员注册时按访客标识自动补记商品专属入口注册事件
     */
    void recordRegisterByVisitorIfPresent(String visitorId, Long userId);

    /**
     * 订单支付成功后，按订单商品匹配用户最近一次商品入口访问并记录 ORDER_PAID 归因。
     */
    void recordOrderPaidByUser(Long userId, Long orderId, Integer payPrice,
                               java.util.Collection<Long> spuIds);

    // ========== 前台解析 ==========

    /**
     * 前台解析商品专属入口（@PermitAll）
     */
    AppProductEntryResolveRespVO resolveEntry(String code, String visitorId, Long userId, String ip, Integer terminal);

}
