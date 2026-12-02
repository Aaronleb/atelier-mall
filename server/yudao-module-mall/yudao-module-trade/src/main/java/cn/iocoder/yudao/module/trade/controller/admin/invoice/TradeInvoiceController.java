package cn.iocoder.yudao.module.trade.controller.admin.invoice;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceIssueReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoicePageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceRejectReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.invoice.vo.TradeInvoiceRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.invoice.TradeInvoiceDO;
import cn.iocoder.yudao.module.trade.service.invoice.TradeInvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 交易发票")
@RestController
@RequestMapping("/trade/invoice")
@Validated
public class TradeInvoiceController {

    @Resource
    private TradeInvoiceService tradeInvoiceService;

    @GetMapping("/page")
    @Operation(summary = "获得发票分页")
    @PreAuthorize("@ss.hasPermission('trade:invoice:query')")
    public CommonResult<PageResult<TradeInvoiceRespVO>> getInvoicePage(@Valid TradeInvoicePageReqVO pageReqVO) {
        PageResult<TradeInvoiceDO> pageResult = tradeInvoiceService.getInvoicePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TradeInvoiceRespVO.class));
    }

    @PutMapping("/issue")
    @Operation(summary = "发票开票")
    @PreAuthorize("@ss.hasPermission('trade:invoice:update')")
    public CommonResult<Boolean> issueInvoice(@Valid @RequestBody TradeInvoiceIssueReqVO reqVO) {
        tradeInvoiceService.issueInvoice(reqVO);
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "发票驳回")
    @PreAuthorize("@ss.hasPermission('trade:invoice:update')")
    public CommonResult<Boolean> rejectInvoice(@Valid @RequestBody TradeInvoiceRejectReqVO reqVO) {
        tradeInvoiceService.rejectInvoice(reqVO);
        return success(true);
    }

}
