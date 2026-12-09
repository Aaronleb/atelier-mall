package cn.iocoder.yudao.module.trade.controller.app.brokerage;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain.AppCaptainApplyReqVO;
import cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain.AppCaptainApplyRespVO;
import cn.iocoder.yudao.module.trade.service.brokerage.TradeCaptainApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - 团长申请与审核状态")
@RestController
@RequestMapping("/trade/captain/apply")
@Validated
public class AppCaptainApplyController {

    @Resource
    private TradeCaptainApplyService tradeCaptainApplyService;

    @GetMapping("/my")
    @Operation(summary = "获取我的团长申请状态与佣金政策")
    public CommonResult<AppCaptainApplyRespVO> getMyApply() {
        return success(tradeCaptainApplyService.getMyApply(getLoginUserId()));
    }

    @PostMapping("/submit")
    @Operation(summary = "提交团长申请")
    public CommonResult<Long> submitApply(@Valid @RequestBody AppCaptainApplyReqVO reqVO) {
        return success(tradeCaptainApplyService.submitApply(getLoginUserId(), reqVO));
    }

}
