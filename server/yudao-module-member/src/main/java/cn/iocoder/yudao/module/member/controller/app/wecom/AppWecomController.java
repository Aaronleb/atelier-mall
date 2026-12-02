package cn.iocoder.yudao.module.member.controller.app.wecom;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.service.wecom.WecomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 企微联动")
@RestController
@RequestMapping("/member/wecom")
@Validated
public class AppWecomController {

    @Resource
    private WecomService wecomService;

    @GetMapping("/status")
    @Operation(summary = "查询我的企微关联状态")
    public CommonResult<Map<String, Object>> getStatus() {
        return success(wecomService.getAppStatus(getLoginUserId()));
    }

}
