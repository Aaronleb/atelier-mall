package cn.iocoder.yudao.module.member.controller.admin.wecom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 绑定企微联系人 Request VO")
@Data
public class WecomContactSaveReqVO {

    @Schema(description = "会员编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会员编号不能为空")
    private Long userId;
    @Schema(description = "企微外部联系人ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "外部联系人ID不能为空")
    private String externalUserid;
    @Schema(description = "企微员工ID")
    private String followUserId;
    @Schema(description = "备注")
    private String remark;

}
