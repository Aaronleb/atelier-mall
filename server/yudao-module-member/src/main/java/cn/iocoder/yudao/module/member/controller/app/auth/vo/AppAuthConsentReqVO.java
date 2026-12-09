package cn.iocoder.yudao.module.member.controller.app.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 APP - 记录协议与成年确认 Request VO")
@Data
public class AppAuthConsentReqVO {

    @Schema(description = "用户协议版本号", example = "V2.0")
    private String agreementVersion;

    @Schema(description = "隐私政策版本号", example = "V2.0")
    private String privacyVersion;

    @Schema(description = "是否确认已满 18 周岁", example = "true")
    private Boolean adultConfirmed;

    @Schema(description = "同意场景", example = "LOGIN")
    private String consentScene;

}
