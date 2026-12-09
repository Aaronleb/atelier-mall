package cn.iocoder.yudao.module.member.controller.app.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - 协议与成年确认记录 Response VO")
@Data
public class AppAuthConsentRespVO {

    private Long id;
    private Long userId;
    private String agreementVersion;
    private String privacyVersion;
    private Boolean adultConfirmed;
    private String consentScene;
    private LocalDateTime consentTime;

}
