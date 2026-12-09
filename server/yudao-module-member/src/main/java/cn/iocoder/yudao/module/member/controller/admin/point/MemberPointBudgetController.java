package cn.iocoder.yudao.module.member.controller.admin.point;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.point.vo.MemberPointBudgetSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointBudgetDO;
import cn.iocoder.yudao.module.member.service.point.MemberPointBudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 积分周期预算")
@RestController
@RequestMapping("/member/point/budget")
@Validated
public class MemberPointBudgetController {

    @Resource
    private MemberPointBudgetService budgetService;

    @PostMapping("/create")
    @Operation(summary = "创建积分周期预算")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<Long> createBudget(@Valid @RequestBody MemberPointBudgetSaveReqVO reqVO) {
        MemberPointBudgetDO budget = BeanUtils.toBean(reqVO, MemberPointBudgetDO.class);
        return success(budgetService.createBudget(budget));
    }

    @PutMapping("/update")
    @Operation(summary = "更新积分周期预算")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<Boolean> updateBudget(@Valid @RequestBody MemberPointBudgetSaveReqVO reqVO) {
        MemberPointBudgetDO budget = BeanUtils.toBean(reqVO, MemberPointBudgetDO.class);
        budgetService.updateBudget(budget);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "启停积分周期预算")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<Boolean> updateBudgetStatus(@RequestParam("id") Long id,
                                                    @RequestParam("status") Integer status,
                                                    @RequestParam(value = "remark", required = false) String remark) {
        budgetService.updateBudgetStatus(id, status, remark);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除积分周期预算")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<Boolean> deleteBudget(@RequestParam("id") Long id) {
        budgetService.deleteBudget(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取积分周期预算详情")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<MemberPointBudgetDO> getBudget(@RequestParam("id") Long id) {
        return success(budgetService.getBudget(id));
    }

    @GetMapping("/active")
    @Operation(summary = "获取当前生效积分预算")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<MemberPointBudgetDO> getActiveBudget() {
        return success(budgetService.getActiveBudget());
    }

    @GetMapping("/page")
    @Operation(summary = "获取积分周期预算分页")
    @PreAuthorize("@ss.hasPermission('member:point-budget:manage')")
    public CommonResult<PageResult<MemberPointBudgetDO>> getBudgetPage(
            PageParam pageParam,
            @RequestParam(value = "periodType", required = false) String periodType,
            @RequestParam(value = "periodKey", required = false) String periodKey,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(budgetService.getBudgetPage(pageParam, periodType, periodKey, status));
    }

}
