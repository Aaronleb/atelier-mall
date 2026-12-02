package cn.iocoder.yudao.module.trade.controller.admin.workbench;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.trade.dal.dataobject.aftersale.AfterSaleDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.invoice.TradeInvoiceDO;
import cn.iocoder.yudao.module.trade.dal.dataobject.order.TradeOrderDO;
import cn.iocoder.yudao.module.trade.dal.mysql.aftersale.AfterSaleMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.invoice.TradeInvoiceMapper;
import cn.iocoder.yudao.module.trade.dal.mysql.order.TradeOrderMapper;
import cn.iocoder.yudao.module.trade.enums.order.TradeOrderStatusEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 工作台待办")
@RestController
@RequestMapping("/trade/workbench")
@Validated
public class TradeWorkbenchController {

    @Resource
    private TradeOrderMapper tradeOrderMapper;
    @Resource
    private TradeInvoiceMapper tradeInvoiceMapper;
    @Resource
    private AfterSaleMapper afterSaleMapper;

    @GetMapping("/todo")
    @Operation(summary = "获得工作台待办数量（PRD A14）")
    @PreAuthorize("@ss.hasPermission('trade:order:query')")
    public CommonResult<Map<String, Long>> getTodoCount() {
        Map<String, Long> result = new HashMap<>();
        // 待发货
        result.put("waitDelivery", tradeOrderMapper.selectCount(new LambdaQueryWrapperX<TradeOrderDO>()
                .eq(TradeOrderDO::getStatus, TradeOrderStatusEnum.UNDELIVERED.getStatus())));
        // 礼赠待填地址：已支付但收礼人未领取
        result.put("waitGiftAddress", tradeOrderMapper.selectCount(new LambdaQueryWrapperX<TradeOrderDO>()
                .eq(TradeOrderDO::getGiftFlag, true)
                .eq(TradeOrderDO::getGiftClaimStatus, 0)
                .in(TradeOrderDO::getStatus, TradeOrderStatusEnum.UNDELIVERED.getStatus(),
                        TradeOrderStatusEnum.DELIVERED.getStatus(), TradeOrderStatusEnum.COMPLETED.getStatus())));
        // 待开票
        result.put("waitInvoice", tradeInvoiceMapper.selectCount(new LambdaQueryWrapperX<TradeInvoiceDO>()
                .eq(TradeInvoiceDO::getStatus, 0)));
        // 待审核售后
        result.put("waitAfterSale", afterSaleMapper.selectCount(new LambdaQueryWrapperX<AfterSaleDO>()
                .eq(AfterSaleDO::getStatus, 10)));
        return success(result);
    }

}