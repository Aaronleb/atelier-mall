package cn.iocoder.yudao.module.system.controller.admin.v2audit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - V2 运营与越权审计日志 Response VO")
@Data
public class MallV2AuditLogRespVO {

    @Schema(description = "审计日志编号")
    private Long id;

    @Schema(description = "事件类型")
    private String eventType;

    @Schema(description = "用户编号")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "角色编码列表")
    private String roleCodes;

    @Schema(description = "请求方法")
    private String requestMethod;

    @Schema(description = "请求路径")
    private String requestUrl;

    @Schema(description = "目标资源")
    private String targetResource;

    @Schema(description = "变更前摘要")
    private String beforeSummary;

    @Schema(description = "变更后摘要")
    private String afterSummary;

    @Schema(description = "结果状态")
    private String resultStatus;

    @Schema(description = "拦截或结果原因")
    private String reason;

    @Schema(description = "客户端 IP")
    private String clientIp;

    @Schema(description = "记录时间")
    private LocalDateTime createTime;

}
