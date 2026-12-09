package cn.iocoder.yudao.module.member.controller.admin.profile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 会员原始资料字段保存 Request VO（V2 FR-031）")
@Data
public class MemberProfileQuestionSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "字段/题目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "口味偏好")
    @NotBlank(message = "题目不能为空")
    private String title;

    @Schema(description = "类型：1 单选 2 多选", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "阶段：1 核心 2 更多", example = "1")
    private Integer stage;

    @Schema(description = "用途说明（前台展示给会员）", example = "用于为您推荐更贴合口味的酒款与礼遇")
    private String purpose;

    @Schema(description = "采集入口：PROFILE_PAGE / POST_REGISTER / POST_ORDER / ALL", example = "PROFILE_PAGE")
    private String collectEntry;

    @Schema(description = "是否必填（默认 false，非必要资料允许跳过）", example = "false")
    private Boolean required;

    @Schema(description = "是否允许同步第三方平台", example = "false")
    private Boolean allowThirdPartySync;

    @Schema(description = "第三方目标字段映射键", example = "taste_preference")
    private String thirdPartyFieldKey;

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
        @Schema(description = "选项文案", example = "果香清爽")
        private String label;
        @Schema(description = "排序", example = "1")
        private Integer sort;
        @Schema(description = "状态", example = "0")
        private Integer status;
    }

}
