package cn.iocoder.yudao.module.member.controller.admin.wecom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 企微标签同步 Request VO")
@Data
public class WecomSyncReqVO {

    @Schema(description = "会员编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "会员编号不能为空")
    private Long userId;
    @Schema(description = "要同步的标签编号")
    private List<Long> tagIds;

}
