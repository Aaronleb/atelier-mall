package cn.iocoder.yudao.module.trade.controller.admin.referral;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.trade.controller.admin.referral.vo.*;
import cn.iocoder.yudao.module.trade.service.referral.TradeMemberReferralService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 普通会员单层积分推荐")
@RestController
@RequestMapping("/trade/referral")
@Validated
public class TradeReferralController {

    @Resource
    private TradeMemberReferralService tradeMemberReferralService;

    @GetMapping("/page")
    @Operation(summary = "获得推荐全链路分页")
    @PreAuthorize("@ss.hasPermission('trade:referral:query')")
    public CommonResult<PageResult<TradeReferralRespVO>> getReferralPage(@Valid TradeReferralPageReqVO reqVO) {
        return success(tradeMemberReferralService.getAdminReferralPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得推荐全链路详情")
    @PreAuthorize("@ss.hasPermission('trade:referral:query')")
    public CommonResult<TradeReferralRespVO> getReferral(@RequestParam("id") Long id) {
        return success(tradeMemberReferralService.getAdminReferral(id));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出普通会员推荐记录 Excel")
    @PreAuthorize("@ss.hasPermission('trade:referral:export')")
    public void exportReferralExcel(@Valid TradeReferralPageReqVO reqVO, HttpServletResponse response) throws IOException {
        List<TradeReferralRespVO> list = tradeMemberReferralService.getAdminReferralExportList(reqVO);
        ExcelUtils.write(response, "普通会员积分推荐记录.xls", "推荐记录", TradeReferralRespVO.class, list);
    }

    @PutMapping("/rebind")
    @Operation(summary = "异常改绑推荐关系（完整审计留痕）")
    @PreAuthorize("@ss.hasPermission('trade:referral:rebind')")
    public CommonResult<Boolean> rebindReferral(@Valid @RequestBody TradeReferralRebindReqVO reqVO) {
        String operator = String.valueOf(SecurityFrameworkUtils.getLoginUserId());
        tradeMemberReferralService.rebindReferral(reqVO, operator);
        return success(true);
    }

    @PostMapping("/reprocess-pending")
    @Operation(summary = "补发因 oq012 规则未冻结而挂起的推荐首单奖励")
    @PreAuthorize("@ss.hasPermission('trade:referral:rebind')")
    public CommonResult<Integer> reprocessPendingRewards() {
        return success(tradeMemberReferralService.reprocessPendingRewards());
    }

    @GetMapping("/audit-page")
    @Operation(summary = "获得推荐异常改绑审计记录分页")
    @PreAuthorize("@ss.hasPermission('trade:referral:query')")
    public CommonResult<PageResult<TradeReferralAuditRespVO>> getAuditPage(@Valid TradeReferralAuditPageReqVO reqVO) {
        return success(tradeMemberReferralService.getAdminAuditPage(reqVO));
    }

}
