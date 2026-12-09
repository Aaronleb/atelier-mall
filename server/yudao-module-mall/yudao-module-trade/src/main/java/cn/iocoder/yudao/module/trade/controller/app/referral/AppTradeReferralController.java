package cn.iocoder.yudao.module.trade.controller.app.referral;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralBindReqVO;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralEntryRespVO;
import cn.iocoder.yudao.module.trade.controller.app.referral.vo.AppTradeReferralRecordRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.referral.TradeMemberReferralDO;
import cn.iocoder.yudao.module.trade.service.referral.TradeMemberReferralService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 APP - 普通会员单层积分推荐")
@RestController
@RequestMapping("/trade/referral")
@Validated
public class AppTradeReferralController {

    @Resource
    private TradeMemberReferralService tradeMemberReferralService;

    @GetMapping("/my-entry")
    @Operation(summary = "获得我的个人推荐入口与积分规则（单层，无现金佣金）")
    public CommonResult<AppTradeReferralEntryRespVO> getMyEntry() {
        return success(tradeMemberReferralService.getMyEntry(getLoginUserId()));
    }

    @GetMapping("/page")
    @Operation(summary = "获得我的单层推荐记录分页（仅积分状态）")
    public CommonResult<PageResult<AppTradeReferralRecordRespVO>> getReferralPage(@Valid PageParam pageParam) {
        return success(tradeMemberReferralService.getAppReferralPage(getLoginUserId(), pageParam));
    }

    @PostMapping("/bind")
    @Operation(summary = "建立普通会员单层推荐关系")
    public CommonResult<Long> bindReferral(@Valid @RequestBody AppTradeReferralBindReqVO reqVO) {
        TradeMemberReferralDO referral = tradeMemberReferralService.bindReferral(getLoginUserId(), reqVO);
        return success(referral.getId());
    }

}
