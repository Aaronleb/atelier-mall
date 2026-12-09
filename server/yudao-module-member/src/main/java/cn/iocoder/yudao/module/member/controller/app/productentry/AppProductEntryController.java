package cn.iocoder.yudao.module.member.controller.app.productentry;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.controller.app.productentry.vo.AppProductEntryResolveRespVO;
import cn.iocoder.yudao.module.member.service.productentry.ProductEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getTerminal;

@Tag(name = "用户 App - 商品专属链接/二维码解析（V2 FR-091）")
@RestController
@RequestMapping("/member/product-entry")
@Validated
public class AppProductEntryController {

    @Resource
    private ProductEntryService productEntryService;

    @GetMapping("/resolve")
    @PermitAll
    @Operation(summary = "解析商品专属入口（有效直达目标商品并记录访问，停用/过期/下架返回明确失效状态）")
    @Parameter(name = "code", description = "唯一渠道码", required = true)
    @Parameter(name = "visitorId", description = "访客标识（可选）")
    public CommonResult<AppProductEntryResolveRespVO> resolve(
            @RequestParam("code") String code,
            @RequestParam(value = "visitorId", required = false) String visitorId) {
        return success(productEntryService.resolveEntry(code, visitorId, getLoginUserId(), getClientIP(), getTerminal()));
    }

}
