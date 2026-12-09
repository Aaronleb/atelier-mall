package cn.iocoder.yudao.module.member.controller.admin.productentry;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.productentry.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.audit.MemberDataAuditLogDO;
import cn.iocoder.yudao.module.member.dal.mysql.audit.MemberDataAuditLogMapper;
import cn.iocoder.yudao.module.member.service.productentry.ProductEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 商品专属链接/二维码与入口统计（V2 FR-091 ~ FR-092）")
@RestController
@RequestMapping("/member/product-entry")
@Validated
public class ProductEntryController {

    @Resource
    private ProductEntryService productEntryService;
    @Resource
    private MemberDataAuditLogMapper auditLogMapper;

    @GetMapping("/page")
    @Operation(summary = "获得商品专属入口分页")
    @PreAuthorize("@ss.hasPermission('member:product-entry:query')")
    public CommonResult<PageResult<ProductEntryRespVO>> getEntryPage(@Valid ProductEntryPageReqVO reqVO) {
        return success(productEntryService.getEntryPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得商品专属入口详情")
    @Parameter(name = "id", description = "入口编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:product-entry:query')")
    public CommonResult<ProductEntryRespVO> getEntry(@RequestParam("id") Long id) {
        return success(productEntryService.getEntry(id));
    }

    @PostMapping("/create")
    @Operation(summary = "创建商品专属入口")
    @PreAuthorize("@ss.hasPermission('member:product-entry:update')")
    public CommonResult<Long> createEntry(@Valid @RequestBody ProductEntrySaveReqVO reqVO) {
        return success(productEntryService.createEntry(reqVO, getLoginUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商品专属入口（修改目标商品自动记录变更历史并保留原 SPU 历史事实）")
    @PreAuthorize("@ss.hasPermission('member:product-entry:update')")
    public CommonResult<Boolean> updateEntry(@Valid @RequestBody ProductEntrySaveReqVO reqVO) {
        productEntryService.updateEntry(reqVO, getLoginUserId());
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "启停商品专属入口")
    @PreAuthorize("@ss.hasPermission('member:product-entry:update')")
    public CommonResult<Boolean> updateEntryStatus(@RequestParam("id") Long id,
                                                   @RequestParam("status") Integer status) {
        productEntryService.updateEntryStatus(id, status);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商品专属入口")
    @PreAuthorize("@ss.hasPermission('member:product-entry:update')")
    public CommonResult<Boolean> deleteEntry(@RequestParam("id") Long id) {
        productEntryService.deleteEntry(id);
        return success(true);
    }

    @GetMapping("/stats")
    @Operation(summary = "查询商品专属入口效果统计（含口径说明、最近更新时间及按历史 SPU 事实明细）")
    @PreAuthorize("@ss.hasPermission('member:product-entry:query')")
    public CommonResult<ProductEntryStatsRespVO> getStats(@Valid ProductEntryStatsReqVO reqVO) {
        return success(productEntryService.getStats(reqVO));
    }

    @PostMapping("/record-event")
    @Operation(summary = "记录入口归因事件（REGISTER / ORDER_PAID，供业务联动与核对）")
    @PreAuthorize("@ss.hasPermission('member:product-entry:update')")
    public CommonResult<Boolean> recordEvent(@RequestParam(value = "entryId", required = false) Long entryId,
                                             @RequestParam(value = "channelCode", required = false) String channelCode,
                                             @RequestParam(value = "spuId", required = false) Long spuId,
                                             @RequestParam("eventType") String eventType,
                                             @RequestParam(value = "visitorId", required = false) String visitorId,
                                             @RequestParam(value = "userId", required = false) Long userId,
                                             @RequestParam(value = "orderId", required = false) Long orderId,
                                             @RequestParam(value = "payPrice", required = false) Integer payPrice) {
        productEntryService.recordAttributionEvent(entryId, channelCode, spuId, eventType,
                visitorId, userId, orderId, payPrice);
        return success(true);
    }

    @GetMapping("/export")
    @Operation(summary = "导出商品专属入口效果统计 Excel（含口径与最近更新时间，记录导出审计）")
    @PreAuthorize("@ss.hasPermission('member:product-entry:export')")
    public void exportStats(@Valid ProductEntryStatsReqVO reqVO, HttpServletResponse response) throws IOException {
        try {
            ProductEntryStatsRespVO stats = productEntryService.getStats(reqVO);
            String updatedStr = stats.getLastUpdatedTime() != null
                    ? stats.getLastUpdatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    : "";
            List<ProductEntryStatsExportVO> rows = new ArrayList<>();
            for (ProductEntryStatsRespVO.EntrySummary s : stats.getList()) {
                ProductEntryStatsExportVO row = new ProductEntryStatsExportVO();
                row.setEntryId(s.getEntryId());
                row.setEntryName(s.getEntryName());
                row.setChannelCode(s.getChannelCode());
                row.setCurrentSpuId(s.getCurrentSpuId());
                row.setVisitCount(s.getVisitCount());
                row.setVisitorCount(s.getVisitorCount());
                row.setRegisterCount(s.getRegisterCount());
                row.setPaidOrderCount(s.getPaidOrderCount());
                row.setPaidAmountYuan(BigDecimal.valueOf(s.getPaidAmount() != null ? s.getPaidAmount() : 0L)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP).toPlainString());
                row.setMetricDefinition(stats.getMetricDefinition());
                row.setLastUpdatedTime(updatedStr);
                rows.add(row);
            }
            auditLogMapper.insert(MemberDataAuditLogDO.builder()
                    .actionType("PRODUCT_ENTRY_STATS_EXPORT")
                    .operatorId(getLoginUserId())
                    .queryParamsJson(JsonUtils.toJsonString(reqVO))
                    .fieldScope("STATS")
                    .recordCount(rows.size())
                    .resultStatus("SUCCESS")
                    .remark("商品专属入口效果统计导出")
                    .operateTime(LocalDateTime.now())
                    .build());
            ExcelUtils.write(response, "商品专属入口效果统计.xls", "入口效果统计", ProductEntryStatsExportVO.class, rows);
        } catch (Exception ex) {
            auditLogMapper.insert(MemberDataAuditLogDO.builder()
                    .actionType("PRODUCT_ENTRY_STATS_EXPORT")
                    .operatorId(getLoginUserId())
                    .queryParamsJson(JsonUtils.toJsonString(reqVO))
                    .fieldScope("STATS")
                    .recordCount(0)
                    .resultStatus("FAILED")
                    .remark(StrUtil.maxLength(ex.getMessage(), 200))
                    .operateTime(LocalDateTime.now())
                    .build());
            throw ex;
        }
    }

}
