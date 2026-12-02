package cn.iocoder.yudao.module.member.controller.admin.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 客户来源 Response VO")
@Data
public class MemberSourceRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "来源名称", example = "12 月品鉴会")
    private String name;
    @Schema(description = "专属码", example = "tasting-1212")
    private String code;
    @Schema(description = "来源类型", example = "2")
    private Integer type;
    @Schema(description = "说明")
    private String description;
    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    @Schema(description = "结束时间")
    private LocalDateTime endTime;
    @Schema(description = "排序", example = "0")
    private Integer sort;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
