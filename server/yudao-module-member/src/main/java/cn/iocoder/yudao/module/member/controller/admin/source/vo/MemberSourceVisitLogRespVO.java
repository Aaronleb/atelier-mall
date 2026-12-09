package cn.iocoder.yudao.module.member.controller.admin.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 来源访问日志 Response VO")
@Data
public class MemberSourceVisitLogRespVO {

    private Long id;
    private String visitorId;
    private Long userId;
    private Long sourceId;
    private String sourceCode;
    private String entryType;
    private Long spuId;
    private String recognizeStatus;
    private String unknownReason;
    private Integer bindStatus;
    private LocalDateTime visitTime;
    private String ip;
    private Integer terminal;

}
