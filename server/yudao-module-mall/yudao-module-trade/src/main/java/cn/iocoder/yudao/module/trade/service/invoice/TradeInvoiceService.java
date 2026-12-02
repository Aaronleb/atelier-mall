package cn.iocoder.yudao.module.trade.service.invoice;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceIssueReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoicePageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceRejectReqVO;
import cn.iocoder.yudao.module.trade.controller.app.invoice.vo.AppTradeInvoiceCreateReqVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.invoice.TradeInvoiceDO;

import java.util.List;

/**
 * 交易发票 Service 接口
 */
public interface TradeInvoiceService {

    /**
     * 创建发票申请
     *
     * @param userId 用户编号
     * @param reqVO  申请信息
     * @return 发票编号
     */
    Long createInvoice(Long userId, AppTradeInvoiceCreateReqVO reqVO);

    /**
     * 获得用户的发票列表
     *
     * @param userId 用户编号
     * @return 发票列表
     */
    List<TradeInvoiceDO> getInvoiceList(Long userId);

    /**
     * 获得发票
     *
     * @param id     编号
     * @param userId 用户编号（为空则不校验归属）
     * @return 发票
     */
    TradeInvoiceDO getInvoice(Long id, Long userId);

    /**
     * 获得发票分页
     */
    PageResult<TradeInvoiceDO> getInvoicePage(TradeInvoicePageReqVO reqVO);

    /**
     * 开票
     */
    void issueInvoice(TradeInvoiceIssueReqVO reqVO);

    /**
     * 驳回
     */
    void rejectInvoice(TradeInvoiceRejectReqVO reqVO);

}
