package cn.iocoder.yudao.module.member.controller.admin.wecom.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 企微同步日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WecomSyncLogPageReqVO extends PageParam {

    @Schema(description = "会员编号", example = "1")
    private Long userId;
    @Schema(description = "状态：0 成功 1 失败", example = "1")
    private Integer status;

}
