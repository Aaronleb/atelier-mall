package cn.iocoder.yudao.module.system.service.v2audit;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.v2audit.vo.MallV2AuditLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.dataobject.v2audit.MallV2AuditLogDO;
import cn.iocoder.yudao.module.system.dal.mysql.v2audit.MallV2AuditLogMapper;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * V2 运营与越权审计日志 Service 实现类（FR-090）
 */
@Slf4j
@Service
public class MallV2AuditLogServiceImpl implements MallV2AuditLogService {

    public static final String EVENT_ACCESS_DENIED = "ACCESS_DENIED";
    public static final String RESULT_DENIED = "DENIED";

    @Resource
    private MallV2AuditLogMapper mallV2AuditLogMapper;

    @Resource
    private AdminUserService adminUserService;

    @Resource
    private PermissionService permissionService;

    @Resource
    private RoleService roleService;

    @Override
    public void recordAccessDenied(Long userId, String requestMethod, String requestUrl, String clientIp, String reason) {
        try {
            String username = "anonymous";
            String roleCodes = "";
            if (userId != null) {
                AdminUserDO user = adminUserService.getUser(userId);
                if (user != null) {
                    username = StrUtil.blankToDefault(user.getUsername(), "user#" + userId);
                } else {
                    username = "user#" + userId;
                }
                Set<Long> roleIds = permissionService.getUserRoleIdListByUserIdFromCache(userId);
                if (CollUtil.isNotEmpty(roleIds)) {
                    List<RoleDO> roles = roleService.getRoleList(roleIds);
                    roleCodes = roles.stream()
                            .map(RoleDO::getCode)
                            .filter(StrUtil::isNotBlank)
                            .collect(Collectors.joining(","));
                }
            }

            MallV2AuditLogDO auditLog = MallV2AuditLogDO.builder()
                    .eventType(EVENT_ACCESS_DENIED)
                    .userId(userId)
                    .username(username)
                    .roleCodes(StrUtil.maxLength(roleCodes, 250))
                    .requestMethod(StrUtil.blankToDefault(requestMethod, ""))
                    .requestUrl(StrUtil.maxLength(StrUtil.blankToDefault(requestUrl, ""), 500))
                    .targetResource(StrUtil.maxLength(StrUtil.blankToDefault(requestUrl, ""), 250))
                    .beforeSummary("")
                    .afterSummary("")
                    .resultStatus(RESULT_DENIED)
                    .reason(StrUtil.maxLength(StrUtil.blankToDefault(reason, "权限不足，访问已被拒绝"), 500))
                    .clientIp(StrUtil.blankToDefault(clientIp, ""))
                    .build();
            mallV2AuditLogMapper.insert(auditLog);
        } catch (Exception ex) {
            // 审计记录写入失败不得掩盖原始 403 响应
            log.error("[recordAccessDenied][写入越权审计日志失败 userId={}, url={}]", userId, requestUrl, ex);
        }
    }

    @Override
    public void recordAuditLog(MallV2AuditLogDO logDO) {
        if (logDO == null) {
            return;
        }
        mallV2AuditLogMapper.insert(logDO);
    }

    @Override
    public PageResult<MallV2AuditLogDO> getAuditLogPage(MallV2AuditLogPageReqVO pageReqVO) {
        return mallV2AuditLogMapper.selectPage(pageReqVO);
    }

}
