package cn.iocoder.yudao.module.trade.controller.app.brokerage.vo.captain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "用户 APP - 提交团长申请 Request VO")
@Data
public class AppCaptainApplyReqVO {

    @Schema(description = "真实姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Schema(description = "联系方式（手机号/微信号）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "联系方式不能为空")
    private String contactInfo;

    @Schema(description = "申请理由与推广渠道说明")
    private String applyReason;

    @Schema(description = "同意的协议版本", example = "V2.0")
    private String agreementVersion;

}
