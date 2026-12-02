package cn.iocoder.yudao.module.member.controller.app.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 客户来源 Response VO")
@Data
public class AppMemberSourceRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "来源名称", example = "12 月品鉴会")
    private String name;
    @Schema(description = "来源类型", example = "2")
    private Integer type;
    @Schema(description = "说明")
    private String description;
    @Schema(description = "专属码", example = "tasting-1212")
    private String code;

}
