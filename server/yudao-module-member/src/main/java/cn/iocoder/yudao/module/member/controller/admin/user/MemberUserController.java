package cn.iocoder.yudao.module.member.controller.admin.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceVisitLogRespVO;
import cn.iocoder.yudao.module.member.controller.admin.user.vo.*;
import cn.iocoder.yudao.module.member.convert.user.MemberUserConvert;
import cn.iocoder.yudao.module.member.dal.dataobject.audit.MemberDataAuditLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.group.MemberGroupDO;
import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberLevelDO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.audit.MemberDataAuditLogMapper;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.member.service.group.MemberGroupService;
import cn.iocoder.yudao.module.member.service.level.MemberLevelService;
import cn.iocoder.yudao.module.member.service.point.MemberPointRecordService;
import cn.iocoder.yudao.module.member.service.source.MemberSourceService;
import cn.iocoder.yudao.module.member.service.tag.MemberTagService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.*;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 会员用户")
@RestController
@RequestMapping("/member/user")
@Validated
public class MemberUserController {

    private static final String PERM_VIEW_SENSITIVE = "member:user:view-sensitive";

    @Resource
    private MemberUserService memberUserService;
    @Resource
    private MemberTagService memberTagService;
    @Resource
    private MemberLevelService memberLevelService;
    @Resource
    private MemberGroupService memberGroupService;
    @Resource
    private MemberPointRecordService memberPointRecordService;
    @Resource
    private MemberSourceService memberSourceService;
    @Resource
    private MemberDataAuditLogMapper auditLogMapper;
    @Resource(name = "ss")
    private SecurityFrameworkService securityFrameworkService;

    @PutMapping("/update")
    @Operation(summary = "更新会员用户")
    @PreAuthorize("@ss.hasPermission('member:user:update')")
    public CommonResult<Boolean> updateUser(@Valid @RequestBody MemberUserUpdateReqVO updateReqVO) {
        memberUserService.updateUser(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新会员状态（禁用/启用）")
    @Parameter(name = "id", description = "会员编号", required = true)
    @Parameter(name = "status", description = "状态：0 正常 1 禁用", required = true)
    @PreAuthorize("@ss.hasPermission('member:user:update')")
    public CommonResult<Boolean> updateUserStatus(@RequestParam("id") Long id, @RequestParam("status") Integer status) {
        memberUserService.updateUserStatus(id, status);
        recordAudit("MEMBER_STATUS_CHANGE", "{\"userId\":" + id + ",\"status\":" + status + "}",
                "STATUS", 1, "SUCCESS", "更新会员状态为 " + status);
        return success(true);
    }

    @PutMapping("/update-level")
    @Operation(summary = "更新会员用户等级")
    @PreAuthorize("@ss.hasPermission('member:user:update-level')")
    public CommonResult<Boolean> updateUserLevel(@Valid @RequestBody MemberUserUpdateLevelReqVO updateReqVO) {
        memberLevelService.updateUserLevel(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-point")
    @Operation(summary = "更新会员用户积分")
    @PreAuthorize("@ss.hasPermission('member:user:update-point')")
    public CommonResult<Boolean> updateUserPoint(@Valid @RequestBody MemberUserUpdatePointReqVO updateReqVO) {
        memberPointRecordService.createPointRecord(updateReqVO.getId(), updateReqVO.getPoint(),
                MemberPointBizTypeEnum.ADMIN, String.valueOf(getLoginUserId()));
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会员用户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:user:query')")
    public CommonResult<MemberUserRespVO> getUser(@RequestParam("id") Long id) {
        MemberUserDO user = memberUserService.getUser(id);
        if (user == null) {
            return success(null);
        }
        MemberUserRespVO userVO = MemberUserConvert.INSTANCE.convert03(user);
        if (user.getLevelId() != null) {
            MemberLevelDO level = memberLevelService.getLevel(userVO.getLevelId());
            if (level != null) {
                userVO.setLevelName(level.getName());
            }
        }
        Map<Long, String> sourceNameMap = buildSourceNameMap();
        fillSourceNames(userVO, sourceNameMap);
        applySensitiveMaskIfNeeded(userVO, hasSensitivePermission());
        return success(userVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得会员用户分页")
    @PreAuthorize("@ss.hasPermission('member:user:query')")
    public CommonResult<PageResult<MemberUserRespVO>> getUserPage(@Valid MemberUserPageReqVO pageVO) {
        PageResult<MemberUserDO> pageResult = memberUserService.getUserPage(pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty());
        }

        // 处理用户标签返显
        Set<Long> tagIds = pageResult.getList().stream()
                .map(MemberUserDO::getTagIds)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        List<MemberTagDO> tags = memberTagService.getTagList(tagIds);
        // 处理用户级别返显
        List<MemberLevelDO> levels = memberLevelService.getLevelList(
                convertSet(pageResult.getList(), MemberUserDO::getLevelId));
        // 处理用户分组返显
        List<MemberGroupDO> groups = memberGroupService.getGroupList(
                convertSet(pageResult.getList(), MemberUserDO::getGroupId));
        PageResult<MemberUserRespVO> respPage = MemberUserConvert.INSTANCE.convertPage(pageResult, tags, levels, groups);

        // V2 FR-021 / FR-022: 填充首次/最近来源名称 & 按权限脱敏敏感字段
        Map<Long, String> sourceNameMap = buildSourceNameMap();
        boolean canViewSensitive = hasSensitivePermission();
        respPage.getList().forEach(vo -> {
            fillSourceNames(vo, sourceNameMap);
            applySensitiveMaskIfNeeded(vo, canViewSensitive);
        });
        return success(respPage);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出会员用户 Excel（按当前筛选与字段权限脱敏，并记录审计日志）")
    @PreAuthorize("@ss.hasPermission('member:user:export')")
    public void exportUserExcel(@Valid MemberUserPageReqVO pageVO, HttpServletResponse response) throws IOException {
        pageVO.setPageNo(1);
        pageVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        boolean canViewSensitive = hasSensitivePermission();
        String fieldScope = canViewSensitive ? "FULL" : "MASKED";
        try {
            PageResult<MemberUserDO> pageResult = memberUserService.getUserPage(pageVO);
            Map<Long, String> sourceNameMap = buildSourceNameMap();
            List<MemberUserExportVO> exportList = new ArrayList<>();
            for (MemberUserDO user : pageResult.getList()) {
                MemberUserExportVO vo = new MemberUserExportVO();
                vo.setId(user.getId());
                vo.setNickname(user.getNickname());
                vo.setMobile(canViewSensitive ? user.getMobile() : maskMobile(user.getMobile()));
                vo.setEmail(canViewSensitive ? user.getEmail() : maskEmail(user.getEmail()));
                vo.setStatusText(CommonStatusEnum.isDisable(user.getStatus()) ? "禁用" : "正常");
                vo.setFirstSourceName(user.getSourceId() != null ? sourceNameMap.get(user.getSourceId()) : null);
                vo.setFirstSourceCode(user.getFirstSourceCode());
                vo.setLastSourceName(user.getLastSourceId() != null ? sourceNameMap.get(user.getLastSourceId()) : null);
                vo.setLastSourceCode(user.getLastSourceCode());
                vo.setSourceUnknownReason(user.getSourceUnknownReason());
                vo.setPoint(user.getPoint());
                vo.setCreateTime(user.getCreateTime());
                exportList.add(vo);
            }
            recordAudit("MEMBER_EXPORT", JsonUtils.toJsonString(pageVO), fieldScope,
                    exportList.size(), "SUCCESS", "会员列表导出");
            ExcelUtils.write(response, "会员列表.xls", "会员列表", MemberUserExportVO.class, exportList);
        } catch (Exception ex) {
            recordAudit("MEMBER_EXPORT", JsonUtils.toJsonString(pageVO), fieldScope,
                    0, "FAILED", StrUtil.maxLength(ex.getMessage(), 200));
            throw ex;
        }
    }

    @GetMapping("/source-history")
    @Operation(summary = "获得会员来源访问历史（V2 FR-022）")
    @Parameter(name = "userId", description = "会员编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:user:query')")
    public CommonResult<List<MemberSourceVisitLogRespVO>> getUserSourceHistory(@RequestParam("userId") Long userId) {
        return success(BeanUtils.toBean(memberSourceService.getUserVisitLogs(userId), MemberSourceVisitLogRespVO.class));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "获得近期会员数据导出与状态变更审计日志（V2 FR-022）")
    @PreAuthorize("@ss.hasPermission('member:user:query')")
    public CommonResult<List<MemberDataAuditLogDO>> getAuditLogs(
            @RequestParam(value = "actionType", required = false) String actionType,
            @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        return success(auditLogMapper.selectRecentByAction(actionType, limit));
    }

    @GetMapping("/select-page")
    @Operation(summary = "获得可选择的会员分页")
    @PreAuthorize("@ss.hasPermission('member:user:query')")
    public CommonResult<PageResult<MemberUserRespVO>> getUserSelectPage(@Valid MemberUserPageReqVO pageReqVO) {
        pageReqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        PageResult<MemberUserDO> pageResult = memberUserService.getUserPage(pageReqVO);
        return success(new PageResult<>(convertList(pageResult.getList(), this::convertUserSelectRespVO),
                pageResult.getTotal()));
    }

    @GetMapping("/select-list")
    @Operation(summary = "根据编号获得已选会员")
    @Parameter(name = "ids", description = "会员编号列表", required = true, example = "[1024, 2048]")
    @PreAuthorize("@ss.hasPermission('member:user:query')")
    public CommonResult<List<MemberUserRespVO>> getUserSelectList(
            @RequestParam("ids") @Size(max = 1000) List<Long> ids) {
        List<MemberUserDO> users = memberUserService.getUserList(ids);
        return success(convertList(users, this::convertUserSelectRespVO));
    }

    private MemberUserRespVO convertUserSelectRespVO(MemberUserDO user) {
        MemberUserRespVO userVO = new MemberUserRespVO();
        userVO.setId(user.getId());
        userVO.setNickname(user.getNickname());
        userVO.setAvatar(user.getAvatar());
        return userVO;
    }

    private Map<Long, String> buildSourceNameMap() {
        List<MemberSourceDO> sources = memberSourceService.getSourceList();
        return convertMap(sources, MemberSourceDO::getId, MemberSourceDO::getName);
    }

    private void fillSourceNames(MemberUserRespVO vo, Map<Long, String> sourceNameMap) {
        if (vo.getSourceId() != null) {
            vo.setFirstSourceName(sourceNameMap.get(vo.getSourceId()));
        }
        if (vo.getLastSourceId() != null) {
            vo.setLastSourceName(sourceNameMap.get(vo.getLastSourceId()));
        }
    }

    private boolean hasSensitivePermission() {
        try {
            return securityFrameworkService != null && securityFrameworkService.hasPermission(PERM_VIEW_SENSITIVE);
        } catch (Exception ignored) {
            return false;
        }
    }

    private void applySensitiveMaskIfNeeded(MemberUserRespVO vo, boolean canViewSensitive) {
        if (canViewSensitive || vo == null) {
            return;
        }
        vo.setMobile(maskMobile(vo.getMobile()));
        vo.setEmail(maskEmail(vo.getEmail()));
        if (StrUtil.isNotBlank(vo.getName())) {
            vo.setName(DesensitizedUtil.chineseName(vo.getName()));
        }
    }

    private String maskMobile(String mobile) {
        return StrUtil.isBlank(mobile) ? mobile : DesensitizedUtil.mobilePhone(mobile);
    }

    private String maskEmail(String email) {
        return StrUtil.isBlank(email) ? email : DesensitizedUtil.email(email);
    }

    private void recordAudit(String actionType, String queryParamsJson, String fieldScope,
                             int recordCount, String resultStatus, String remark) {
        try {
            auditLogMapper.insert(MemberDataAuditLogDO.builder()
                    .actionType(actionType)
                    .operatorId(getLoginUserId())
                    .queryParamsJson(queryParamsJson)
                    .fieldScope(fieldScope)
                    .recordCount(recordCount)
                    .resultStatus(resultStatus)
                    .remark(remark)
                    .operateTime(LocalDateTime.now())
                    .build());
        } catch (Exception ignored) {
            // 审计落库异常不掩盖主业务异常
        }
    }

}
