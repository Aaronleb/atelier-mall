package cn.iocoder.yudao.module.member.controller.admin.profile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 画像题目保存 Request VO")
@Data
public class MemberProfileQuestionSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "题目", requiredMode = Schema.RequiredMode.REQUIRED, example = "消费用途")
    @NotBlank(message = "题目不能为空")
    private String title;

    @Schema(description = "类型：1 单选 2 多选", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "阶段：1 核心 2 更多", example = "1")
    private Integer stage;

    @Schema(description = "排序", example = "10")
    private Integer sort;

    @Schema(description = "状态：0 启用 1 停用", example = "0")
    private Integer status;

    @Schema(description = "选项列表")
    private List<Option> options;

    @Data
    public static class Option {
        @Schema(description = "编号（编辑时传递）")
        private Long id;
        @Schema(description = "选项文案", example = "自饮")
        private String label;
        @Schema(description = "排序", example = "1")
        private Integer sort;
        @Schema(description = "状态", example = "0")
        private Integer status;
    }

}
