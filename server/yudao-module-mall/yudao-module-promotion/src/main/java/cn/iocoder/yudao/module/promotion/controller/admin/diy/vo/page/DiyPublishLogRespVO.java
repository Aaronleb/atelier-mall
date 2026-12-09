package cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 装修页面发布审计 Response VO")
@Data
public class DiyPublishLogRespVO {

    @Schema(description = "日志编号")
    private Long id;

    @Schema(description = "装修页面编号")
    private Long pageId;

    @Schema(description = "装修页面名称")
    private String pageName;

    @Schema(description = "模板编号")
    private Long templateId;

    @Schema(description = "动作类型：DRAFT_SAVE / PUBLISH")
    private String actionType;

    @Schema(description = "操作人编号")
    private Long operatorId;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "变更前摘要")
    private String beforeSummary;

    @Schema(description = "变更后摘要")
    private String afterSummary;

    @Schema(description = "目标校验是否通过")
    private Boolean targetCheckPassed;

    @Schema(description = "目标校验明细")
    private String targetCheckDetail;

    @Schema(description = "发布状态：SUCCESS / FAILED")
    private String publishStatus;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "发布版本号")
    private Integer publishedVersion;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;

}
