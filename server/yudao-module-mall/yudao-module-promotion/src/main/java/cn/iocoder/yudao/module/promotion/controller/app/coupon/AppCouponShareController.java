package cn.iocoder.yudao.module.promotion.controller.app.coupon;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import jakarta.annotation.security.PermitAll;
import cn.iocoder.yudao.module.promotion.service.couponshare.CouponShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 优惠券分享领取")
@RestController
@RequestMapping("/promotion/coupon/share")
@Validated
public class AppCouponShareController {

    @Resource
    private CouponShareService couponShareService;

    @PostMapping("/create")
    @Operation(summary = "创建优惠券分享链接")
    @Parameter(name = "templateId", description = "优惠券模板编号", required = true)
    public CommonResult<Map<String, Object>> createShare(@RequestParam("templateId") Long templateId) {
        return success(couponShareService.createShare(getLoginUserId(), templateId));
    }

    @GetMapping("/get")
    @Operation(summary = "查询分享详情")
    @PermitAll
    public CommonResult<Map<String, Object>> getShare(@RequestParam("token") String token) {
        return success(couponShareService.getShare(token));
    }

    @PostMapping("/receive")
    @Operation(summary = "领取分享的优惠券")
    @Parameter(name = "token", description = "分享令牌", required = true)
    public CommonResult<Boolean> receive(@RequestParam("token") String token) {
        couponShareService.receive(getLoginUserId(), token);
        return success(true);
    }

}