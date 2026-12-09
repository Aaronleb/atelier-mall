package cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 装修页面属性 Response VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DiyPagePropertyRespVO extends DiyPageBaseVO {

    @Schema(description = "装修页面编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "31209")
    private Long id;

    @Schema(description = "页面属性（编辑态优先返回草稿，否则返回线上已发布属性）", example = "[]")
    private String property;

    @Schema(description = "草稿属性", example = "[]")
    private String draftProperty;

    @Schema(description = "线上已发布版本号", example = "1")
    private Integer publishedVersion;

}
