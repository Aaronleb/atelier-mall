package cn.iocoder.yudao.module.member.controller.admin.tag.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 标签组保存 Request VO")
@Data
public class MemberTagGroupSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "标签组名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "画像标签")
    @NotBlank(message = "标签组名称不能为空")
    private String name;

    @Schema(description = "默认来源类型：1 自报 2 人工 3 订单行为 4 获客", example = "1")
    private Integer sourceType;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

}
