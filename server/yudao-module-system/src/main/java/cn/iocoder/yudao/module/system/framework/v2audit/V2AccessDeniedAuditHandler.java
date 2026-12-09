package cn.iocoder.yudao.module.system.framework.v2audit;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.system.service.v2audit.MallV2AuditLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants.FORBIDDEN;

/**
 * V2 越权访问统一审计拦截器（PRD FR-090 / EVT-101）
 * <p>
 * 优先级高于框架默认 GlobalExceptionHandler，在不侵入共享框架类的前提下，
 * 拦截 @PreAuthorize 触发的 AccessDeniedException，自动落库到 mall_v2_audit_log 并返回 403。
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class V2AccessDeniedAuditHandler {

    @Resource
    private MallV2AuditLogService mallV2AuditLogService;

    @ExceptionHandler(value = AccessDeniedException.class)
    public CommonResult<?> handleAccessDeniedException(HttpServletRequest request, AccessDeniedException ex) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            userId = WebFrameworkUtils.getLoginUserId(request);
        }
        String uri = request.getRequestURI();
        String method = request.getMethod();
        String clientIp = ServletUtils.getClientIP(request);
        log.warn("[V2AccessDeniedAuditHandler][越权拦截 userId={}, method={}, uri={}]", userId, method, uri);
        mallV2AuditLogService.recordAccessDenied(userId, method, uri, clientIp, ex.getMessage());
        return CommonResult.error(FORBIDDEN);
    }

}
