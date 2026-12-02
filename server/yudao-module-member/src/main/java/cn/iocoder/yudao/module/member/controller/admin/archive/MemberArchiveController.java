package cn.iocoder.yudao.module.member.controller.admin.archive;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.archive.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.archive.MemberFollowRecordDO;
import cn.iocoder.yudao.module.member.service.archive.MemberArchiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 会员档案")
@RestController
@RequestMapping("/member/archive")
@Validated
public class MemberArchiveController {

    @Resource
    private MemberArchiveService memberArchiveService;

    @PutMapping("/tag/assign")
    @Operation(summary = "人工打标")
    @Parameter(name = "userId", description = "会员编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:archive:update')")
    public CommonResult<Boolean> assignTags(@RequestParam("userId") Long userId,
                                            @RequestBody List<Long> tagIds) {
        memberArchiveService.assignTags(userId, tagIds);
        return success(true);
    }

    @DeleteMapping("/tag/remove")
    @Operation(summary = "取消人工标签")
    @Parameter(name = "userId", description = "会员编号", required = true)
    @Parameter(name = "tagId", description = "标签编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:archive:update')")
    public CommonResult<Boolean> removeTag(@RequestParam("userId") Long userId,
                                           @RequestParam("tagId") Long tagId) {
        memberArchiveService.removeTag(userId, tagId);
        return success(true);
    }

    @GetMapping("/tag/list")
    @Operation(summary = "获得会员标签列表")
    @PreAuthorize("@ss.hasPermission('member:archive:query')")
    public CommonResult<List<MemberArchiveRespVO.Tag>> getUserTags(@RequestParam("userId") Long userId) {
        return success(memberArchiveService.getUserTags(userId));
    }

    @PostMapping("/follow/create")
    @Operation(summary = "新增跟进记录")
    @PreAuthorize("@ss.hasPermission('member:archive:update')")
    public CommonResult<Long> addFollow(@Valid @RequestBody MemberFollowSaveReqVO reqVO) {
        return success(memberArchiveService.addFollow(reqVO));
    }

    @GetMapping("/follow/list")
    @Operation(summary = "获得跟进记录列表")
    @PreAuthorize("@ss.hasPermission('member:archive:query')")
    public CommonResult<List<MemberFollowRecordDO>> getFollowList(@RequestParam("userId") Long userId) {
        return success(memberArchiveService.getFollowList(userId));
    }

    @GetMapping("/get")
    @Operation(summary = "获得会员档案")
    @PreAuthorize("@ss.hasPermission('member:archive:query')")
    public CommonResult<MemberArchiveRespVO> getArchive(@RequestParam("userId") Long userId) {
        return success(memberArchiveService.getArchive(userId));
    }

    @PostMapping("/filter-page")
    @Operation(summary = "会员筛选分页")
    @PreAuthorize("@ss.hasPermission('member:archive:query')")
    public CommonResult<PageResult<MemberFilterRespVO>> filterMembers(@Valid @RequestBody MemberFilterReqVO reqVO) {
        return success(memberArchiveService.filterMembers(reqVO));
    }

    @GetMapping("/statistics")
    @Operation(summary = "客户看板统计")
    @PreAuthorize("@ss.hasPermission('member:archive:query')")
    public CommonResult<java.util.Map<String, Object>> getStatistics() {
        return success(memberArchiveService.getStatistics());
    }

    @GetMapping("/export")
    @Operation(summary = "会员筛选导出")
    @PreAuthorize("@ss.hasPermission('member:archive:query')")
    public void exportMembers(@Valid MemberFilterReqVO reqVO, HttpServletResponse response) throws Exception {
        List<MemberExportVO> list = memberArchiveService.getExportList(reqVO);
        ExcelUtils.write(response, "会员筛选结果.xlsx", "数据", MemberExportVO.class, list);
    }

}
