package cn.iocoder.yudao.module.trade.controller.admin.brokerage;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyAuditReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyLogRespVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.brokerage.vo.captain.CaptainApplyRespVO;
import cn.iocoder.yudao.module.trade.service.brokerage.TradeCaptainApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 团长申请审核")
@RestController
@RequestMapping("/trade/captain/apply")
@Validated
public class TradeCaptainApplyController {

    @Resource
    private TradeCaptainApplyService tradeCaptainApplyService;

    @GetMapping("/page")
    @Operation(summary = "获得团长申请分页")
    @PreAuthorize("@ss.hasPermission('trade:captain-apply:query')")
    public CommonResult<PageResult<CaptainApplyRespVO>> getApplyPage(@Valid CaptainApplyPageReqVO reqVO) {
        return success(tradeCaptainApplyService.getAdminApplyPage(reqVO));
    }

    @PutMapping("/audit")
    @Operation(summary = "审核/停用/恢复团长申请（乐观锁防并发）")
    @PreAuthorize("@ss.hasPermission('trade:captain-apply:audit')")
    public CommonResult<Boolean> auditApply(@Valid @RequestBody CaptainApplyAuditReqVO reqVO) {
        String auditor = String.valueOf(SecurityFrameworkUtils.getLoginUserId());
        tradeCaptainApplyService.auditApply(reqVO, auditor);
        return success(true);
    }

    @GetMapping("/logs")
    @Operation(summary = "获得团长申请审核变更日志")
    @PreAuthorize("@ss.hasPermission('trade:captain-apply:query')")
    public CommonResult<List<CaptainApplyLogRespVO>> getApplyLogs(@RequestParam("applyId") Long applyId) {
        return success(tradeCaptainApplyService.getAdminApplyLogs(applyId));
    }

}
