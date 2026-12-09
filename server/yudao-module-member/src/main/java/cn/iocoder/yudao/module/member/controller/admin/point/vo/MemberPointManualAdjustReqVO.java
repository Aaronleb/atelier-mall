package cn.iocoder.yudao.module.member.controller.admin.point.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 会员积分人工调整 Request VO")
@Data
public class MemberPointManualAdjustReqVO {

    @Schema(description = "会员编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会员编号不能为空")
    private Long userId;

    @Schema(description = "变动积分值（正数增加，负数扣减）", requiredMode = Schema.RequiredMode.REQUIRED, example = "50")
    @NotNull(message = "变动积分值不能为空")
    private Integer adjustPoint;

    @Schema(description = "调整原因（必填，业务层强校验）", requiredMode = Schema.RequiredMode.REQUIRED, example = "客诉补偿")
    private String reason;

    @Schema(description = "凭证说明/工单号", example = "TICKET-20261209-001")
    private String voucherDesc;

}
