package cn.iocoder.yudao.module.trade.controller.admin.payreconcile;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionHandleReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionPageReqVO;
import cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo.TradePayReconcileExceptionRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.payreconcile.TradePayReconcileExceptionDO;
import cn.iocoder.yudao.module.trade.service.payreconcile.TradePayReconcileExceptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 支付对账异常")
@RestController
@RequestMapping("/trade/pay-reconcile")
@Validated
public class TradePayReconcileExceptionController {

    @Resource
    private TradePayReconcileExceptionService reconcileExceptionService;

    @GetMapping("/page")
    @Operation(summary = "获得支付对账异常分页")
    @PreAuthorize("@ss.hasPermission('trade:pay-reconcile:query')")
    public CommonResult<PageResult<TradePayReconcileExceptionRespVO>> getPage(@Valid TradePayReconcileExceptionPageReqVO pageReqVO) {
        PageResult<TradePayReconcileExceptionDO> pageResult = reconcileExceptionService.getExceptionPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TradePayReconcileExceptionRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得支付对账异常详情")
    @Parameter(name = "id", description = "异常记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('trade:pay-reconcile:query')")
    public CommonResult<TradePayReconcileExceptionRespVO> get(@RequestParam("id") Long id) {
        TradePayReconcileExceptionDO record = reconcileExceptionService.getException(id);
        return success(BeanUtils.toBean(record, TradePayReconcileExceptionRespVO.class));
    }

    @PutMapping("/handle")
    @Operation(summary = "核查处理支付对账异常")
    @PreAuthorize("@ss.hasPermission('trade:pay-reconcile:handle')")
    public CommonResult<Boolean> handle(@Valid @RequestBody TradePayReconcileExceptionHandleReqVO reqVO) {
        reconcileExceptionService.handleException(getLoginUserId(), reqVO);
        return success(true);
    }

}
