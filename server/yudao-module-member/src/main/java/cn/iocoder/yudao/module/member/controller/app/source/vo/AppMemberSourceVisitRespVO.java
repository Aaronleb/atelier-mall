package cn.iocoder.yudao.module.member.controller.app.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 上报来源访问 Response VO（V2 FR-021）")
@Data
public class AppMemberSourceVisitRespVO {

    private Long visitLogId;
    private String visitorId;
    private Long userId;
    private Long sourceId;
    private String sourceCode;
    private String sourceName;
    private String recognizeStatus;
    private String unknownReason;
    private Long firstSourceId;
    private String firstSourceCode;
    private Long lastSourceId;
    private String lastSourceCode;
    private LocalDateTime visitTime;

}
