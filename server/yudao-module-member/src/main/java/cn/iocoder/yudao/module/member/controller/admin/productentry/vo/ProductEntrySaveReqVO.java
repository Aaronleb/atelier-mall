package cn.iocoder.yudao.module.member.controller.admin.productentry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 商品专属入口保存 Request VO（V2 FR-091）")
@Data
public class ProductEntrySaveReqVO {

    private Long id;

    @Schema(description = "入口名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "品鉴会限量款专属码")
    @NotBlank(message = "入口名称不能为空")
    @Size(max = 128, message = "入口名称长度不能超过 128 个字符")
    private String name;

    @Schema(description = "唯一渠道码（留空自动生成）", example = "entry-wine-001")
    @Size(max = 64, message = "渠道码长度不能超过 64 个字符")
    private String channelCode;

    @Schema(description = "目标商品 SPU 编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "633")
    @NotNull(message = "目标商品不能为空")
    private Long spuId;

    @Schema(description = "启停状态：0 启用 1 停用", example = "0")
    private Integer status;

    @Schema(description = "有效期开始时间")
    private LocalDateTime startTime;

    @Schema(description = "有效期结束时间")
    private LocalDateTime endTime;

    @Schema(description = "备注/目标变更原因")
    private String remark;

}
