package cn.iocoder.yudao.module.member.controller.admin.tag;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.tag.vo.MemberTagGroupSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagGroupDO;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberTagGroupMapper;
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

@Tag(name = "管理后台 - 会员标签组")
@RestController
@RequestMapping("/member/tag-group")
@Validated
public class MemberTagGroupController {

    @Resource
    private MemberTagGroupMapper memberTagGroupMapper;

    @GetMapping("/list")
    @Operation(summary = "获得标签组列表")
    @PreAuthorize("@ss.hasPermission('member:tag:query')")
    public CommonResult<List<MemberTagGroupDO>> getTagGroupList() {
        return success(memberTagGroupMapper.selectListAll());
    }

    @PostMapping("/create")
    @Operation(summary = "创建标签组")
    @PreAuthorize("@ss.hasPermission('member:tag:update')")
    public CommonResult<Long> createTagGroup(@Valid @RequestBody MemberTagGroupSaveReqVO reqVO) {
        MemberTagGroupDO group = BeanUtils.toBean(reqVO, MemberTagGroupDO.class);
        if (group.getStatus() == null) {
            group.setStatus(0);
        }
        if (group.getSort() == null) {
            group.setSort(0);
        }
        memberTagGroupMapper.insert(group);
        return success(group.getId());
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签组")
    @PreAuthorize("@ss.hasPermission('member:tag:update')")
    public CommonResult<Boolean> updateTagGroup(@Valid @RequestBody MemberTagGroupSaveReqVO reqVO) {
        memberTagGroupMapper.updateById(BeanUtils.toBean(reqVO, MemberTagGroupDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签组")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:tag:update')")
    public CommonResult<Boolean> deleteTagGroup(@RequestParam("id") Long id) {
        memberTagGroupMapper.deleteById(id);
        return success(true);
    }

}
