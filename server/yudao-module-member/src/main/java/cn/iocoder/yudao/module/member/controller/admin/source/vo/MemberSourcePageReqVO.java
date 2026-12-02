package cn.iocoder.yudao.module.member.controller.admin.source.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 客户来源分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberSourcePageReqVO extends PageParam {

    @Schema(description = "来源名称", example = "品鉴会")
    private String name;
    @Schema(description = "来源类型", example = "2")
    private Integer type;
    @Schema(description = "状态", example = "0")
    private Integer status;

}
