package cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.page;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 装修页面发布审计分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DiyPublishLogPageReqVO extends PageParam {

    @Schema(description = "装修页面编号", example = "1")
    private Long pageId;

    @Schema(description = "动作类型：DRAFT_SAVE / PUBLISH", example = "PUBLISH")
    private String actionType;

    @Schema(description = "发布状态：SUCCESS / FAILED", example = "SUCCESS")
    private String publishStatus;

    @Schema(description = "操作人名称", example = "admin")
    private String operatorName;

}
