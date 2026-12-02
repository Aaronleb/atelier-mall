package cn.iocoder.yudao.module.member.controller.app.profile;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileQuestionnaireRespVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileSubmitReqVO;
import cn.iocoder.yudao.module.member.service.profile.MemberProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 动态画像")
@RestController
@RequestMapping("/member/profile")
@Validated
public class AppMemberProfileController {

    @Resource
    private MemberProfileService memberProfileService;

    @GetMapping("/questionnaire")
    @Operation(summary = "获得画像问卷（含我的答案）")
    public CommonResult<AppMemberProfileQuestionnaireRespVO> getQuestionnaire() {
        return success(memberProfileService.getQuestionnaire(getLoginUserId()));
    }

    @PostMapping("/submit")
    @Operation(summary = "提交画像答案")
    public CommonResult<Boolean> submitAnswers(@Valid @RequestBody AppMemberProfileSubmitReqVO reqVO) {
        memberProfileService.submitAnswers(getLoginUserId(), reqVO);
        return success(true);
    }

    @GetMapping("/answers")
    @Operation(summary = "获得我的画像答案")
    public CommonResult<Map<Long, List<Long>>> getAnswers() {
        return success(memberProfileService.getAnswerMap(getLoginUserId()));
    }

}
