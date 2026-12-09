package cn.iocoder.yudao.module.system.controller.admin.v2audit;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.v2audit.vo.MallV2AuditLogPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.v2audit.vo.MallV2AuditLogRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.v2audit.MallV2AuditLogDO;
import cn.iocoder.yudao.module.system.service.v2audit.MallV2AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - V2 运营与越权审计日志（只读查询，严禁删除 · PRD FR-090）
 */
@Tag(name = "管理后台 - V2 运营与越权审计日志")
@RestController
@RequestMapping("/system/v2-audit-log")
@Validated
public class MallV2AuditLogController {

    @Resource
    private MallV2AuditLogService mallV2AuditLogService;

    @GetMapping("/page")
    @Operation(summary = "获得 V2 运营与越权审计日志分页")
    @PreAuthorize("@ss.hasPermission('system:v2-audit-log:query')")
    public CommonResult<PageResult<MallV2AuditLogRespVO>> getAuditLogPage(@Valid MallV2AuditLogPageReqVO pageReqVO) {
        PageResult<MallV2AuditLogDO> pageResult = mallV2AuditLogService.getAuditLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MallV2AuditLogRespVO.class));
    }

}
