package cn.iocoder.yudao.module.member.controller.admin.wecom;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.wecom.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomConfigDO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomContactDO;
import cn.iocoder.yudao.module.member.dal.dataobject.wecom.WecomSyncLogDO;
import cn.iocoder.yudao.module.member.service.wecom.WecomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 企微联动")
@RestController
@RequestMapping("/member/wecom")
@Validated
public class WecomController {

    @Resource
    private WecomService wecomService;

    @GetMapping("/config/get")
    @Operation(summary = "获得企微配置")
    @PreAuthorize("@ss.hasPermission('member:wecom:query')")
    public CommonResult<Map<String, Object>> getConfig() {
        WecomConfigDO config = wecomService.getConfig();
        Map<String, Object> result = new HashMap<>();
        result.put("enabled", config.getEnabled());
        result.put("corpid", config.getCorpid());
        result.put("agentId", config.getAgentId());
        result.put("secretConfigured", config.getSecret() != null && !config.getSecret().isEmpty());
        result.put("syncTags", config.getSyncTags());
        return success(result);
    }

    @PutMapping("/config/save")
    @Operation(summary = "保存企微配置")
    @PreAuthorize("@ss.hasPermission('member:wecom:update')")
    public CommonResult<Boolean> saveConfig(@Valid @RequestBody WecomConfigSaveReqVO reqVO) {
        wecomService.saveConfig(reqVO);
        return success(true);
    }

    @GetMapping("/contact/page")
    @Operation(summary = "获得企微联系人分页")
    @PreAuthorize("@ss.hasPermission('member:wecom:query')")
    public CommonResult<PageResult<WecomContactDO>> getContactPage(@Valid WecomContactPageReqVO reqVO) {
        return success(wecomService.getContactPage(reqVO));
    }

    @PostMapping("/contact/bind")
    @Operation(summary = "绑定会员与企微联系人")
    @PreAuthorize("@ss.hasPermission('member:wecom:update')")
    public CommonResult<Boolean> bindContact(@Valid @RequestBody WecomContactSaveReqVO reqVO) {
        wecomService.bindContact(reqVO);
        return success(true);
    }

    @DeleteMapping("/contact/unbind")
    @Operation(summary = "解除绑定")
    @Parameter(name = "userId", description = "会员编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:wecom:update')")
    public CommonResult<Boolean> unbindContact(@RequestParam("userId") Long userId) {
        wecomService.unbindContact(userId);
        return success(true);
    }

    @PostMapping("/sync-tag")
    @Operation(summary = "同步会员标签到企微")
    @PreAuthorize("@ss.hasPermission('member:wecom:update')")
    public CommonResult<String> syncTags(@Valid @RequestBody WecomSyncReqVO reqVO) {
        return success(wecomService.syncTags(reqVO));
    }

    @GetMapping("/log/page")
    @Operation(summary = "获得同步日志分页")
    @PreAuthorize("@ss.hasPermission('member:wecom:query')")
    public CommonResult<PageResult<WecomSyncLogDO>> getSyncLogPage(@Valid WecomSyncLogPageReqVO reqVO) {
        return success(wecomService.getSyncLogPage(reqVO));
    }

}
