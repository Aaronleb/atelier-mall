package cn.iocoder.yudao.module.promotion.controller.admin.pointexchange;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRecordPageReqVO;
import cn.iocoder.yudao.module.promotion.controller.admin.pointexchange.vo.PointExchangeRuleSaveReqVO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRecordDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange.PointExchangeRuleDO;
import cn.iocoder.yudao.module.promotion.service.pointexchange.PointExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 积分兑券")
@RestController
@RequestMapping("/promotion/point-exchange")
@Validated
public class PointExchangeController {

    @Resource
    private PointExchangeService pointExchangeService;

    @GetMapping("/rule/list")
    @Operation(summary = "获得积分兑券规则列表")
    @PreAuthorize("@ss.hasPermission('promotion:point-exchange:query')")
    public CommonResult<List<PointExchangeRuleDO>> getRuleList() {
        return success(pointExchangeService.getRuleListAll());
    }

    @PostMapping("/rule/create")
    @Operation(summary = "创建积分兑券规则")
    @PreAuthorize("@ss.hasPermission('promotion:point-exchange:update')")
    public CommonResult<Long> createRule(@Valid @RequestBody PointExchangeRuleSaveReqVO reqVO) {
        return success(pointExchangeService.createRule(reqVO));
    }

    @PutMapping("/rule/update")
    @Operation(summary = "更新积分兑券规则")
    @PreAuthorize("@ss.hasPermission('promotion:point-exchange:update')")
    public CommonResult<Boolean> updateRule(@Valid @RequestBody PointExchangeRuleSaveReqVO reqVO) {
        pointExchangeService.updateRule(reqVO);
        return success(true);
    }

    @DeleteMapping("/rule/delete")
    @Operation(summary = "删除积分兑券规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('promotion:point-exchange:update')")
    public CommonResult<Boolean> deleteRule(@RequestParam("id") Long id) {
        pointExchangeService.deleteRule(id);
        return success(true);
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得积分兑券记录分页")
    @PreAuthorize("@ss.hasPermission('promotion:point-exchange:query')")
    public CommonResult<PageResult<PointExchangeRecordDO>> getRecordPage(@Valid PointExchangeRecordPageReqVO reqVO) {
        return success(pointExchangeService.getRecordPage(reqVO));
    }

}
