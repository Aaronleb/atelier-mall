package cn.iocoder.yudao.module.trade.controller.app.gift;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftClaimReqVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftInfoRespVO;
import cn.iocoder.yudao.module.trade.controller.app.gift.vo.AppTradeGiftShareRespVO;
import cn.iocoder.yudao.module.trade.service.gift.TradeGiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 礼赠")
@RestController
@RequestMapping("/trade/gift")
@Validated
public class AppTradeGiftController {

    @Resource
    private TradeGiftService tradeGiftService;

    @GetMapping("/get")
    @PermitAll
    @Operation(summary = "获得礼赠信息（收礼人免登录）")
    @Parameter(name = "token", description = "领取令牌", required = true)
    public CommonResult<AppTradeGiftInfoRespVO> getGiftInfo(@RequestParam("token") String token) {
        return success(tradeGiftService.getGiftInfo(token));
    }

    @PostMapping("/claim")
    @PermitAll
    @Operation(summary = "收礼人领取礼赠并填写收货地址")
    public CommonResult<Boolean> claimGift(@Valid @RequestBody AppTradeGiftClaimReqVO reqVO) {
        tradeGiftService.claimGift(reqVO);
        return success(true);
    }

    @GetMapping("/share")
    @Operation(summary = "获得礼赠分享信息（下单人）")
    @Parameter(name = "orderId", description = "订单编号", required = true)
    public CommonResult<AppTradeGiftShareRespVO> getGiftShareInfo(@RequestParam("orderId") Long orderId) {
        return success(tradeGiftService.getGiftShareInfo(orderId, getLoginUserId()));
    }

}
