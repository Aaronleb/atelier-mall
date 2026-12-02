package cn.iocoder.yudao.module.member.controller.admin.wecom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 企微联动配置保存 Request VO")
@Data
public class WecomConfigSaveReqVO {

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;
    @Schema(description = "企业微信 CorpId")
    private String corpid;
    @Schema(description = "应用 AgentId")
    private String agentId;
    @Schema(description = "应用 Secret（留空表示不修改）")
    private String secret;
    @Schema(description = "是否自动同步标签", example = "true")
    private Boolean syncTags;

}
