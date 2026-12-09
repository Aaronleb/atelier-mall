package cn.iocoder.yudao.module.member.controller.admin.point;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.point.vo.MemberPointRewardRuleSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRewardRuleDO;
import cn.iocoder.yudao.module.member.service.point.MemberPointRewardRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 积分奖励规则")
@RestController
@RequestMapping("/member/point/reward-rule")
@Validated
public class MemberPointRewardRuleController {

    @Resource
    private MemberPointRewardRuleService rewardRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建积分奖励规则")
    @PreAuthorize("@ss.hasPermission('member:point-rule:manage')")
    public CommonResult<Long> createRewardRule(@Valid @RequestBody MemberPointRewardRuleSaveReqVO reqVO) {
        MemberPointRewardRuleDO rule = BeanUtils.toBean(reqVO, MemberPointRewardRuleDO.class);
        return success(rewardRuleService.createRewardRule(rule));
    }

    @PutMapping("/update")
    @Operation(summary = "更新积分奖励规则（版本号自增并记录变更审计）")
    @PreAuthorize("@ss.hasPermission('member:point-rule:manage')")
    public CommonResult<Boolean> updateRewardRule(@Valid @RequestBody MemberPointRewardRuleSaveReqVO reqVO) {
        MemberPointRewardRuleDO rule = BeanUtils.toBean(reqVO, MemberPointRewardRuleDO.class);
        rewardRuleService.updateRewardRule(rule);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "启停积分奖励规则")
    @PreAuthorize("@ss.hasPermission('member:point-rule:manage')")
    public CommonResult<Boolean> updateRewardRuleStatus(@RequestParam("id") Long id,
                                                        @RequestParam("status") Integer status,
                                                        @RequestParam(value = "changeAuditRemark", required = false) String remark) {
        rewardRuleService.updateRewardRuleStatus(id, status, remark);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除积分奖励规则")
    @PreAuthorize("@ss.hasPermission('member:point-rule:manage')")
    public CommonResult<Boolean> deleteRewardRule(@RequestParam("id") Long id) {
        rewardRuleService.deleteRewardRule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取积分奖励规则详情")
    @PreAuthorize("@ss.hasPermission('member:point-rule:query')")
    public CommonResult<MemberPointRewardRuleDO> getRewardRule(@RequestParam("id") Long id) {
        return success(rewardRuleService.getRewardRule(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获取积分奖励规则分页")
    @PreAuthorize("@ss.hasPermission('member:point-rule:query')")
    public CommonResult<PageResult<MemberPointRewardRuleDO>> getRewardRulePage(
            PageParam pageParam,
            @RequestParam(value = "sceneCode", required = false) String sceneCode,
            @RequestParam(value = "sceneName", required = false) String sceneName,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(rewardRuleService.getRewardRulePage(pageParam, sceneCode, sceneName, status));
    }

    @PostMapping("/grant")
    @Operation(summary = "按场景幂等触发奖励发放（支持防重与限次验证）")
    @PreAuthorize("@ss.hasPermission('member:point-rule:manage')")
    public CommonResult<Map<String, Object>> grantRewardByScene(@RequestParam("userId") Long userId,
                                                                @RequestParam("sceneCode") String sceneCode,
                                                                @RequestParam("bizId") String bizId) {
        boolean granted = rewardRuleService.grantRewardByScene(userId, sceneCode, bizId);
        return success(Map.of(
                "granted", granted,
                "userId", userId,
                "sceneCode", sceneCode,
                "bizId", bizId
        ));
    }

}
