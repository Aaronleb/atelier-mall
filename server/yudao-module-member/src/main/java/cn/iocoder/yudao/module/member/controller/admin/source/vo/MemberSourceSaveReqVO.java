package cn.iocoder.yudao.module.member.controller.admin.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 客户来源新增/修改 Request VO")
@Data
public class MemberSourceSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "来源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "12 月品鉴会")
    @NotBlank(message = "来源名称不能为空")
    @Size(max = 64, message = "来源名称长度不能超过 64 个字符")
    private String name;

    @Schema(description = "专属码", example = "tasting-1212")
    @Size(max = 32, message = "专属码长度不能超过 32 个字符")
    private String code;

    @Schema(description = "来源类型：1 个人推荐 2 线下活动 3 企微老客 4 礼赠收礼 5 团长/合作 6 自然流量 7 其他", example = "2")
    @NotNull(message = "来源类型不能为空")
    private Integer type;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

}
