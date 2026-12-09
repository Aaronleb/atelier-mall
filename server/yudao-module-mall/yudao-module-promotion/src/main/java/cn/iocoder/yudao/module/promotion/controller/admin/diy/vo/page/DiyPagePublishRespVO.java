package cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 装修页面发布结果 Response VO（FR-004）")
@Data
@Builder
public class DiyPagePublishRespVO {

    @Schema(description = "装修页面编号")
    private Long pageId;

    @Schema(description = "发布审计日志编号")
    private Long logId;

    @Schema(description = "发布后的线上版本号")
    private Integer publishedVersion;

    @Schema(description = "发布状态：SUCCESS / FAILED")
    private String publishStatus;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "目标校验明细")
    private String targetCheckDetail;

}
