package cn.iocoder.yudao.module.member.controller.admin.marketing;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.marketing.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.marketing.MarketingRecordDO;
import cn.iocoder.yudao.module.member.service.marketing.MarketingCalendarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 营销日历")
@RestController
@RequestMapping("/member/marketing")
@Validated
public class MarketingCalendarController {

    @Resource
    private MarketingCalendarService marketingCalendarService;

    @GetMapping("/plan/page")
    @Operation(summary = "获得营销计划分页")
    @PreAuthorize("@ss.hasPermission('member:marketing:query')")
    public CommonResult<PageResult<MarketingPlanRespVO>> getPlanPage(@Valid MarketingPlanPageReqVO reqVO) {
        return success(marketingCalendarService.getPlanPage(reqVO));
    }

    @PostMapping("/plan/create")
    @Operation(summary = "创建营销计划")
    @PreAuthorize("@ss.hasPermission('member:marketing:update')")
    public CommonResult<Long> createPlan(@Valid @RequestBody MarketingPlanSaveReqVO reqVO) {
        return success(marketingCalendarService.createPlan(reqVO));
    }

    @PutMapping("/plan/update")
    @Operation(summary = "更新营销计划")
    @PreAuthorize("@ss.hasPermission('member:marketing:update')")
    public CommonResult<Boolean> updatePlan(@Valid @RequestBody MarketingPlanSaveReqVO reqVO) {
        marketingCalendarService.updatePlan(reqVO);
        return success(true);
    }

    @DeleteMapping("/plan/delete")
    @Operation(summary = "删除营销计划")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:marketing:update')")
    public CommonResult<Boolean> deletePlan(@RequestParam("id") Long id) {
        marketingCalendarService.deletePlan(id);
        return success(true);
    }

    @PostMapping("/plan/import")
    @Operation(summary = "导入营销计划（Excel）")
    @PreAuthorize("@ss.hasPermission('member:marketing:update')")
    public CommonResult<MarketingImportResultVO> importPlans(@RequestParam("file") MultipartFile file) {
        return success(marketingCalendarService.importPlans(file));
    }

    @PostMapping("/plan/preview")
    @Operation(summary = "预览目标人群数量")
    @PreAuthorize("@ss.hasPermission('member:marketing:query')")
    public CommonResult<Integer> previewAudience(@RequestBody Map<String, Object> body) {
        List<Long> targetTagIds = parseIdList(body.get("targetTagIds"));
        List<Long> excludeTagIds = parseIdList(body.get("excludeTagIds"));
        Integer matchType = body.get("matchType") == null ? 1 : Integer.valueOf(body.get("matchType").toString());
        return success(marketingCalendarService.previewAudience(targetTagIds, excludeTagIds, matchType).size());
    }

    @PostMapping("/plan/execute")
    @Operation(summary = "执行营销计划（保存人群快照）")
    @Parameter(name = "planId", description = "计划编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:marketing:update')")
    public CommonResult<Long> executePlan(@RequestParam("planId") Long planId) {
        return success(marketingCalendarService.executePlan(planId));
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得执行记录分页")
    @PreAuthorize("@ss.hasPermission('member:marketing:query')")
    public CommonResult<PageResult<MarketingRecordDO>> getRecordPage(@Valid MarketingRecordPageReqVO reqVO) {
        return success(marketingCalendarService.getRecordPage(reqVO));
    }

    @PutMapping("/record/update")
    @Operation(summary = "回填执行结果")
    @PreAuthorize("@ss.hasPermission('member:marketing:update')")
    public CommonResult<Boolean> updateRecord(@Valid @RequestBody MarketingRecordUpdateReqVO reqVO) {
        marketingCalendarService.updateRecord(reqVO);
        return success(true);
    }

    @SuppressWarnings("unchecked")
    private List<Long> parseIdList(Object value) {
        if (!(value instanceof List)) {
            return null;
        }
        return ((List<Object>) value).stream().map(item -> Long.valueOf(item.toString())).toList();
    }

}
