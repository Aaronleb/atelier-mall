package cn.iocoder.yudao.module.system.dal.dataobject.v2audit;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * V2 运营关键操作与越权访问审计日志 DO（PRD FR-090）
 * <p>
 * 只增不删，普通业务角色严禁删除审计记录。
 */
@TableName("mall_v2_audit_log")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallV2AuditLogDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 事件类型：ACCESS_DENIED（越权拦截）/ CRITICAL_OP（高危操作）
     */
    private String eventType;

    /**
     * 操作用户编号
     */
    private Long userId;

    /**
     * 操作用户名
     */
    private String username;

    /**
     * 角色编码列表（逗号分隔）
     */
    private String roleCodes;

    /**
     * HTTP 请求方法
     */
    private String requestMethod;

    /**
     * 请求路径
     */
    private String requestUrl;

    /**
     * 目标资源标识
     */
    private String targetResource;

    /**
     * 变更前摘要
     */
    private String beforeSummary;

    /**
     * 变更后摘要
     */
    private String afterSummary;

    /**
     * 执行结果：DENIED / SUCCESS / FAILED
     */
    private String resultStatus;

    /**
     * 原因或拦截说明
     */
    private String reason;

    /**
     * 客户端 IP
     */
    private String clientIp;

}
