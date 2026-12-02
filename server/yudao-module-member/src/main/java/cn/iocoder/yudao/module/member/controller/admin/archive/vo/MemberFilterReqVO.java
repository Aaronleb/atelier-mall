package cn.iocoder.yudao.module.member.controller.admin.archive.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 会员筛选 Request VO（PRD B05）")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MemberFilterReqVO extends PageParam {

    @Schema(description = "来源编号", example = "1")
    private Long sourceId;
    @Schema(description = "包含标签编号", example = "[1,2]")
    private List<Long> tagIds;
    @Schema(description = "标签匹配方式：1 任一（同组或） 2 全部（跨组且）", example = "1")
    private Integer tagMatchType;
    @Schema(description = "排除标签编号", example = "[5]")
    private List<Long> excludeTagIds;
    @Schema(description = "注册开始时间")
    private LocalDateTime registerStart;
    @Schema(description = "注册结束时间")
    private LocalDateTime registerEnd;
    @Schema(description = "已绑定手机号")
    private Boolean hasMobile;

}
