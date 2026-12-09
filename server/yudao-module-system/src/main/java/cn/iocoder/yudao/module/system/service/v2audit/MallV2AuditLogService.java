package cn.iocoder.yudao.module.system.service.v2audit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.v2audit.vo.MallV2AuditLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.v2audit.MallV2AuditLogDO;

/**
 * V2 运营与越权审计日志 Service 接口（FR-090）
 */
public interface MallV2AuditLogService {

    /**
     * 记录越权访问拦截日志（EVT-101）
     *
     * @param userId 操作用户编号
     * @param requestMethod HTTP 方法
     * @param requestUrl 请求 URI
     * @param clientIp 客户端 IP
     * @param reason 拦截原因
     */
    void recordAccessDenied(Long userId, String requestMethod, String requestUrl, String clientIp, String reason);

    /**
     * 记录后台关键操作审计日志（EVT-100）
     *
     * @param logDO 审计日志对象
     */
    void recordAuditLog(MallV2AuditLogDO logDO);

    /**
     * 分页查询 V2 审计日志（只读，不提供删除接口）
     *
     * @param pageReqVO 分页查询参数
     * @return 审计日志分页
     */
    PageResult<MallV2AuditLogDO> getAuditLogPage(MallV2AuditLogPageReqVO pageReqVO);

}
