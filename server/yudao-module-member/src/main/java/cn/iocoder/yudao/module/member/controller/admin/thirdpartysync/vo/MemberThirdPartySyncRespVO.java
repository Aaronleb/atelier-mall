package cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 第三方资料同步日志 Response VO")
@Data
public class MemberThirdPartySyncRespVO {

    private Long id;
    private Long userId;
    private String maskedUserKey;
    private String bizEvent;
    private Integer fieldVersion;
    private String payloadSummary;
    private String syncStatus;
    private Boolean retryable;
    private Integer retryCount;
    private String errorCode;
    private String errorMsg;
    private String externalId;
    private String idempotentKey;
    private LocalDateTime lastSyncTime;
    private LocalDateTime createTime;

}
