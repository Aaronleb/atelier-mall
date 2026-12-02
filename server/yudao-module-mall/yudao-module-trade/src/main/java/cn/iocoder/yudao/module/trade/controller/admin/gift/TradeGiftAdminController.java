package cn.iocoder.yudao.module.trade.controller.admin.gift;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.trade.service.gift.TradeGiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 礼赠")
@RestController
@RequestMapping("/trade/gift")
@Validated
public class TradeGiftAdminController {

    @Resource
    private TradeGiftService tradeGiftService;

    @PostMapping("/timeout")
    @Operation(summary = "处理超时未领取的礼赠订单（自动退款）")
    @PreAuthorize("@ss.hasPermission('trade:order:update')")
    public CommonResult<Integer> timeoutGiftOrders() {
        return success(tradeGiftService.timeoutGiftOrders());
    }

}
