package cn.iocoder.yudao.module.member.controller.app.productentry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 商品专属入口解析 Response VO（V2 FR-091）")
@Data
public class AppProductEntryResolveRespVO {

    @Schema(description = "入口是否有效可直达")
    private Boolean valid;

    @Schema(description = "失效原因码：VALID / NOT_FOUND / DISABLED / EXPIRED / SPU_OFF_SHELF")
    private String reasonCode;

    @Schema(description = "提示文案")
    private String message;

    private Long entryId;
    private String entryName;
    private String channelCode;
    private Long spuId;
    private String spuName;

    @Schema(description = "有效时的目标商品详情路径")
    private String targetPath;

    @Schema(description = "失效时的兜底返回路径")
    private String fallbackPath;

}
