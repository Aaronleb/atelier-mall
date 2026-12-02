package cn.iocoder.yudao.module.promotion.controller.app.pointexchange;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.promotion.controller.app.pointexchange.vo.AppPointExchangeRuleRespVO;
import cn.iocoder.yudao.module.promotion.service.pointexchange.PointExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 积分兑券")
@RestController
@RequestMapping("/promotion/point-exchange")
@Validated
public class AppPointExchangeController {

    @Resource
    private PointExchangeService pointExchangeService;

    @GetMapping("/list")
    @Operation(summary = "获得可兑换的优惠券列表")
    public CommonResult<List<AppPointExchangeRuleRespVO>> getRuleList() {
        return success(pointExchangeService.getRuleList(getLoginUserId()));
    }

    @PostMapping("/exchange")
    @Operation(summary = "积分兑换优惠券")
    @Parameter(name = "ruleId", description = "规则编号", required = true)
    public CommonResult<Long> exchange(@RequestParam("ruleId") Long ruleId) {
        return success(pointExchangeService.exchange(getLoginUserId(), ruleId));
    }

}
