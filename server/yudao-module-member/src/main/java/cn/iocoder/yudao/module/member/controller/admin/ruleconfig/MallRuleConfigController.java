package cn.iocoder.yudao.module.member.controller.admin.ruleconfig;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig.MallRuleConfigDO;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - V2 规则配置中心（OQ 参数配置与冻结开关）
 */
@Tag(name = "管理后台 - V2 规则配置中心")
@RestController
@RequestMapping("/member/rule-config")
@Validated
public class MallRuleConfigController {

    @Resource
    private MallRuleConfigService mallRuleConfigService;

    @GetMapping("/list")
    @Operation(summary = "查询规则配置列表")
    @PreAuthorize("@ss.hasPermission('member:config:query')")
    public CommonResult<List<MallRuleConfigDO>> getRuleConfigList(
            @RequestParam(value = "moduleName", required = false) String moduleName) {
        return success(mallRuleConfigService.getListByModule(moduleName));
    }

    @GetMapping("/get")
    @Operation(summary = "按 ruleKey 获取单条规则配置")
    @PreAuthorize("@ss.hasPermission('member:config:query')")
    public CommonResult<MallRuleConfigDO> getRuleConfig(@RequestParam("ruleKey") String ruleKey) {
        return success(mallRuleConfigService.getByKey(ruleKey));
    }

    @PostMapping("/save")
    @Operation(summary = "创建或更新规则配置")
    @PreAuthorize("@ss.hasPermission('member:config:save')")
    public CommonResult<Long> saveRuleConfig(@RequestBody MallRuleConfigDO req) {
        return success(mallRuleConfigService.saveOrUpdateRule(req));
    }

    @PutMapping("/freeze")
    @Operation(summary = "切换规则冻结状态")
    @PreAuthorize("@ss.hasPermission('member:config:save')")
    public CommonResult<Boolean> updateFrozenStatus(@RequestParam("ruleKey") String ruleKey,
                                                    @RequestParam("frozen") Boolean frozen,
                                                    @RequestParam(value = "remark", required = false) String remark) {
        mallRuleConfigService.updateFrozenStatus(ruleKey, Boolean.TRUE.equals(frozen), remark);
        return success(true);
    }

}
