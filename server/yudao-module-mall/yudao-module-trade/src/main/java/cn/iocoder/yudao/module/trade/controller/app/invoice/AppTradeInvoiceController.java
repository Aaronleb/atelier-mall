package cn.iocoder.yudao.module.trade.controller.app.invoice;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.trade.controller.app.invoice.vo.AppTradeInvoiceCreateReqVO;
import cn.iocoder.yudao.module.trade.controller.app.invoice.vo.AppTradeInvoiceRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.invoice.TradeInvoiceDO;
import cn.iocoder.yudao.module.trade.service.invoice.TradeInvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

@Tag(name = "用户 App - 交易发票")
@RestController
@RequestMapping("/trade/invoice")
@Validated
public class AppTradeInvoiceController {

    @Resource
    private TradeInvoiceService tradeInvoiceService;

    @PostMapping("/create")
    @Operation(summary = "申请开票")
    public CommonResult<Long> createInvoice(@Valid @RequestBody AppTradeInvoiceCreateReqVO reqVO) {
        return success(tradeInvoiceService.createInvoice(getLoginUserId(), reqVO));
    }

    @GetMapping("/list")
    @Operation(summary = "获得我的发票列表")
    public CommonResult<List<AppTradeInvoiceRespVO>> getInvoiceList() {
        List<TradeInvoiceDO> list = tradeInvoiceService.getInvoiceList(getLoginUserId());
        return success(convertList(list, this::convert));
    }

    @GetMapping("/get")
    @Operation(summary = "获得发票")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<AppTradeInvoiceRespVO> getInvoice(@RequestParam("id") Long id) {
        return success(convert(tradeInvoiceService.getInvoice(id, getLoginUserId())));
    }

    private AppTradeInvoiceRespVO convert(TradeInvoiceDO invoice) {
        AppTradeInvoiceRespVO resp = new AppTradeInvoiceRespVO();
        resp.setId(invoice.getId());
        resp.setOrderId(invoice.getOrderId());
        resp.setType(invoice.getType());
        resp.setTitle(invoice.getTitle());
        resp.setTaxNo(invoice.getTaxNo());
        resp.setContent(invoice.getContent());
        resp.setAmount(invoice.getAmount());
        resp.setStatus(invoice.getStatus());
        resp.setFileUrl(invoice.getFileUrl());
        resp.setRemark(invoice.getRemark());
        resp.setAuditTime(invoice.getAuditTime());
        resp.setCreateTime(invoice.getCreateTime());
        return resp;
    }

}
