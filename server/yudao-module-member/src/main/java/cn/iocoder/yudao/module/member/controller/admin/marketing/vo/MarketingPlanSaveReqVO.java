package cn.iocoder.yudao.module.member.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 营销计划保存 Request VO")
@Data
public class MarketingPlanSaveReqVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "计划名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "12.12 商务礼赠")
    @NotBlank(message = "计划名称不能为空")
    private String name;
    @Schema(description = "计划日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计划日期不能为空")
    private LocalDate planDate;
    @Schema(description = "活动主题")
    private String theme;
    @Schema(description = "触达方式")
    private String channel;
    @Schema(description = "目标标签编号")
    private List<Long> targetTagIds;
    @Schema(description = "排除标签编号")
    private List<Long> excludeTagIds;
    @Schema(description = "商品")
    private String goods;
    @Schema(description = "权益")
    private String benefit;
    @Schema(description = "负责人")
    private String owner;
    @Schema(description = "状态：0 草稿 1 已就绪 2 已执行", example = "1")
    private Integer status;
    @Schema(description = "备注")
    private String remark;

}
