package cn.iocoder.yudao.module.member.controller.admin.point;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.point.vo.MemberPointManualAdjustReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointDeficitLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointManualAdjustLogDO;
import cn.iocoder.yudao.module.member.service.point.MemberPointRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserNickname;

@Tag(name = "管理后台 - 积分人工调整与对账核查")
@RestController
@RequestMapping("/member/point")
@Validated
public class MemberPointManageController {

    @Resource
    private MemberPointRecordService pointRecordService;

    @PostMapping("/manual-adjust")
    @Operation(summary = "管理员人工调整会员积分（权限与查询分离，强制原因与余额校验）")
    @PreAuthorize("@ss.hasPermission('member:point:manual-adjust')")
    public CommonResult<MemberPointManualAdjustLogDO> manualAdjust(@Valid @RequestBody MemberPointManualAdjustReqVO reqVO) {
        Long operatorId = getLoginUserId();
        String operatorName = getLoginUserNickname();
        MemberPointManualAdjustLogDO log = pointRecordService.manualAdjustPoint(
                reqVO.getUserId(), reqVO.getAdjustPoint(), reqVO.getReason(),
                reqVO.getVoucherDesc(), operatorId, operatorName);
        return success(log);
    }

    @GetMapping("/manual-adjust/page")
    @Operation(summary = "获取积分人工调整审计日志分页")
    @PreAuthorize("@ss.hasPermission('member:point:manual-adjust') or @ss.hasPermission('point:record:query')")
    public CommonResult<PageResult<MemberPointManualAdjustLogDO>> getManualAdjustLogPage(
            PageParam pageParam,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "operatorId", required = false) Long operatorId) {
        return success(pointRecordService.getManualAdjustLogPage(pageParam, userId, operatorId));
    }

    @GetMapping("/reconcile")
    @Operation(summary = "积分账户对账（核对 member_user.point 与 SUM(member_point_record.point)）")
    @PreAuthorize("@ss.hasPermission('point:record:query') or @ss.hasPermission('member:point:reconcile')")
    public CommonResult<Map<String, Object>> reconcilePoints(
            @RequestParam(value = "userId", required = false) Long userId) {
        return success(pointRecordService.reconcilePoints(userId));
    }

    @GetMapping("/deficit/page")
    @Operation(summary = "获取退款扣回积分不足差额记录分页")
    @PreAuthorize("@ss.hasPermission('point:record:query') or @ss.hasPermission('member:point:reconcile')")
    public CommonResult<PageResult<MemberPointDeficitLogDO>> getDeficitLogPage(
            PageParam pageParam,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "orderId", required = false) Long orderId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(pointRecordService.getDeficitLogPage(pageParam, userId, orderId, status));
    }

}
