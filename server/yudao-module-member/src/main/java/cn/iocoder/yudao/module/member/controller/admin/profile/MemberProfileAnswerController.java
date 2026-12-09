package cn.iocoder.yudao.module.member.controller.admin.profile;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileSubmitReqVO;
import cn.iocoder.yudao.module.member.service.profile.MemberProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 会员画像答案")
@RestController
@RequestMapping("/member/profile/answer")
@Validated
public class MemberProfileAnswerController {

    @Resource
    private MemberProfileService memberProfileService;

    @GetMapping("/get")
    @Operation(summary = "获得指定会员的画像答案")
    @Parameter(name = "userId", description = "会员编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:profile:query')")
    public CommonResult<Map<Long, List<Long>>> getAnswers(@RequestParam("userId") Long userId) {
        return success(memberProfileService.getAnswerMap(userId));
    }

    @PutMapping("/update")
    @Operation(summary = "修改指定会员的画像答案（保留字段历史，写入第三方同步队列）")
    @PreAuthorize("@ss.hasPermission('member:profile:update')")
    public CommonResult<Boolean> updateAnswers(@RequestParam("userId") Long userId,
                                               @Valid @RequestBody AppMemberProfileSubmitReqVO reqVO) {
        memberProfileService.submitAnswers(userId, reqVO);
        return success(true);
    }

}
