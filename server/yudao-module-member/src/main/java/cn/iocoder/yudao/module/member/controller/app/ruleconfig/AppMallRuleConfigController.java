package cn.iocoder.yudao.module.member.controller.app.ruleconfig;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 用户 App - V2 公开规则说明查询（免登录可见积分说明、协议版本、合规提示）
 */
@Tag(name = "用户 APP - V2 公开规则说明")
@RestController
@RequestMapping("/member/rule-config")
public class AppMallRuleConfigController {

    @Resource
    private MallRuleConfigService mallRuleConfigService;

    @GetMapping("/public-list")
    @Operation(summary = "获取公开规则说明列表")
    @PermitAll
    public CommonResult<List<MallRuleConfigDO>> getPublicRuleList() {
        return success(mallRuleConfigService.getPublicList());
    }

}
