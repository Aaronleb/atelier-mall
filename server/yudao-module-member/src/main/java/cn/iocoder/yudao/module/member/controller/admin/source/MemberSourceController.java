package cn.iocoder.yudao.module.member.controller.admin.source;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourcePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceRespVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceSaveReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceVisitLogPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceVisitLogRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceVisitLogDO;
import cn.iocoder.yudao.module.member.service.source.MemberSourceService;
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

@Tag(name = "管理后台 - 客户来源")
@RestController
@RequestMapping("/member/source")
@Validated
public class MemberSourceController {

    @Resource
    private MemberSourceService memberSourceService;

    @GetMapping("/page")
    @Operation(summary = "获得客户来源分页")
    @PreAuthorize("@ss.hasPermission('member:source:query')")
    public CommonResult<PageResult<MemberSourceRespVO>> getSourcePage(@Valid MemberSourcePageReqVO pageReqVO) {
        PageResult<MemberSourceDO> pageResult = memberSourceService.getSourcePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MemberSourceRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得客户来源列表")
    @PreAuthorize("@ss.hasPermission('member:source:query')")
    public CommonResult<List<MemberSourceRespVO>> getSourceList() {
        return success(BeanUtils.toBean(memberSourceService.getSourceList(), MemberSourceRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "创建客户来源")
    @PreAuthorize("@ss.hasPermission('member:source:update')")
    public CommonResult<Long> createSource(@Valid @RequestBody MemberSourceSaveReqVO reqVO) {
        return success(memberSourceService.createSource(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新客户来源")
    @PreAuthorize("@ss.hasPermission('member:source:update')")
    public CommonResult<Boolean> updateSource(@Valid @RequestBody MemberSourceSaveReqVO reqVO) {
        memberSourceService.updateSource(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除客户来源")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:source:update')")
    public CommonResult<Boolean> deleteSource(@RequestParam("id") Long id) {
        memberSourceService.deleteSource(id);
        return success(true);
    }

    @GetMapping("/visit-log/page")
    @Operation(summary = "获得来源访问日志分页（V2 FR-021）")
    @PreAuthorize("@ss.hasPermission('member:source:query')")
    public CommonResult<PageResult<MemberSourceVisitLogRespVO>> getVisitLogPage(@Valid MemberSourceVisitLogPageReqVO reqVO) {
        PageResult<MemberSourceVisitLogDO> pageResult = memberSourceService.getVisitLogPage(reqVO);
        return success(BeanUtils.toBean(pageResult, MemberSourceVisitLogRespVO.class));
    }

}
