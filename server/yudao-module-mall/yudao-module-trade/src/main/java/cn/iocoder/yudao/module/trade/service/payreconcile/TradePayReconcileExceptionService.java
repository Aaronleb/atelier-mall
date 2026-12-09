package cn.iocoder.yudao.module.trade.service.payreconcile;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionHandleReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionPageReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.payreconcile.TradePayReconcileExceptionDO;

/**
 * 支付对账异常 Service 接口
 */
public interface TradePayReconcileExceptionService {

    /**
     * 独立事务落库支付对账异常记录（即使外层支付回调事务回滚也能保留对账线索）
     */
    Long recordException(Long orderId, String orderNo, Long payOrderId, String exceptionType,
                         Integer orderPayPrice, Integer actualPayPrice, String detailMessage);

    /**
     * 分页查询支付对账异常
     */
    PageResult<TradePayReconcileExceptionDO> getExceptionPage(TradePayReconcileExceptionPageReqVO pageReqVO);

    /**
     * 获取单条异常记录
     */
    TradePayReconcileExceptionDO getException(Long id);

    /**
     * 查询某交易订单最近一条异常记录
     */
    TradePayReconcileExceptionDO getLatestByOrderId(Long orderId);

    /**
     * 管理员核查处理异常记录
     */
    void handleException(Long adminUserId, TradePayReconcileExceptionHandleReqVO handleReqVO);

}
