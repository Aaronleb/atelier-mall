package cn.iocoder.yudao.module.member.controller.admin.thirdpartysync;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo.MemberThirdPartySyncPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo.MemberThirdPartySyncRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.thirdpartysync.MemberThirdPartySyncLogDO;
import cn.iocoder.yudao.module.member.service.thirdpartysync.MemberThirdPartySyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 第三方资料同步日志（V2 FR-032）")
@RestController
@RequestMapping("/member/third-party-sync")
@Validated
public class MemberThirdPartySyncController {

    @Resource
    private MemberThirdPartySyncService syncService;

    @GetMapping("/page")
    @Operation(summary = "获得第三方资料同步日志分页")
    @PreAuthorize("@ss.hasPermission('member:third-party-sync:query')")
    public CommonResult<PageResult<MemberThirdPartySyncRespVO>> getSyncLogPage(@Valid MemberThirdPartySyncPageReqVO reqVO) {
        PageResult<MemberThirdPartySyncLogDO> page = syncService.getSyncLogPage(reqVO);
        return success(BeanUtils.toBean(page, MemberThirdPartySyncRespVO.class));
    }

    @PostMapping("/retry")
    @Operation(summary = "手工重试单条可重试的第三方同步记录")
    @Parameter(name = "id", description = "同步日志编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:third-party-sync:retry')")
    public CommonResult<MemberThirdPartySyncRespVO> retrySync(@RequestParam("id") Long id) {
        MemberThirdPartySyncLogDO updated = syncService.retrySync(id);
        return success(BeanUtils.toBean(updated, MemberThirdPartySyncRespVO.class));
    }

    @PostMapping("/resync-user")
    @Operation(summary = "对指定会员发起手工补同步")
    @Parameter(name = "userId", description = "会员编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:third-party-sync:retry')")
    public CommonResult<MemberThirdPartySyncRespVO> manualResyncUser(@RequestParam("userId") Long userId) {
        MemberThirdPartySyncLogDO logDO = syncService.manualResyncUser(userId);
        return success(BeanUtils.toBean(logDO, MemberThirdPartySyncRespVO.class));
    }

}
