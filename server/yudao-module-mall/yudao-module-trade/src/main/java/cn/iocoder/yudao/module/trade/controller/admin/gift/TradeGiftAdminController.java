package cn.iocoder.yudao.module.trade.controller.admin.gift;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftManualActionReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.gift.vo.TradeGiftRespVO;
import cn.iocoder.yudao.module.trade.service.gift.TradeGiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 礼赠管理（V2 双维度查询与异常处理）")
@RestController
@RequestMapping("/trade/gift")
@Validated
public class TradeGiftAdminController {

    @Resource
    private TradeGiftService tradeGiftService;

    @GetMapping("/page")
    @Operation(summary = "获得礼赠记录分页（支持送礼人/收礼人双维度查询）")
    @PreAuthorize("@ss.hasAnyPermissions('trade:gift:query', 'trade:order:query')")
    public CommonResult<PageResult<TradeGiftRespVO>> getGiftPage(@Valid TradeGiftPageReqVO reqVO) {
        return success(tradeGiftService.getGiftPage(reqVO));
    }

    @PostMapping("/timeout")
    @Operation(summary = "批量处理超时未领取的礼赠订单（自动退款）")
    @PreAuthorize("@ss.hasAnyPermissions('trade:gift:update', 'trade:order:update')")
    public CommonResult<Integer> timeoutGiftOrders() {
        return success(tradeGiftService.timeoutGiftOrders());
    }

    @PostMapping("/manual-timeout")
    @Operation(summary = "授权手工触发单笔礼赠超时处理（留审计日志）")
    @PreAuthorize("@ss.hasAnyPermissions('trade:gift:update', 'trade:order:update')")
    public CommonResult<Boolean> manualTimeoutGift(@Valid @RequestBody TradeGiftManualActionReqVO reqVO) {
        return success(tradeGiftService.manualTimeoutGift(reqVO, getLoginUserId()));
    }

    @PostMapping("/manual-cancel")
    @Operation(summary = "授权手工取消单笔礼赠订单（留审计日志）")
    @PreAuthorize("@ss.hasAnyPermissions('trade:gift:update', 'trade:order:update')")
    public CommonResult<Boolean> manualCancelGift(@Valid @RequestBody TradeGiftManualActionReqVO reqVO) {
        return success(tradeGiftService.manualCancelGift(reqVO, getLoginUserId()));
    }

}
