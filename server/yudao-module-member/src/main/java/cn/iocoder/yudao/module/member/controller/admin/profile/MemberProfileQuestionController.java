package cn.iocoder.yudao.module.member.controller.admin.profile;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionRespVO;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionSaveReqVO;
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

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 动态画像")
@RestController
@RequestMapping("/member/profile/question")
@Validated
public class MemberProfileQuestionController {

    @Resource
    private MemberProfileService memberProfileService;

    @GetMapping("/list")
    @Operation(summary = "获得画像题目列表（含选项）")
    @PreAuthorize("@ss.hasPermission('member:profile:query')")
    public CommonResult<List<MemberProfileQuestionRespVO>> getQuestionList() {
        return success(memberProfileService.getQuestionList());
    }

    @PostMapping("/create")
    @Operation(summary = "创建画像题目")
    @PreAuthorize("@ss.hasPermission('member:profile:update')")
    public CommonResult<Long> createQuestion(@Valid @RequestBody MemberProfileQuestionSaveReqVO reqVO) {
        return success(memberProfileService.createQuestion(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新画像题目")
    @PreAuthorize("@ss.hasPermission('member:profile:update')")
    public CommonResult<Boolean> updateQuestion(@Valid @RequestBody MemberProfileQuestionSaveReqVO reqVO) {
        memberProfileService.updateQuestion(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除画像题目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:profile:update')")
    public CommonResult<Boolean> deleteQuestion(@RequestParam("id") Long id) {
        memberProfileService.deleteQuestion(id);
        return success(true);
    }

}
