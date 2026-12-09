package cn.iocoder.yudao.module.member.controller.app.source.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 上报来源访问 Request VO（V2 FR-021）")
@Data
public class AppMemberSourceVisitReqVO {

    @Schema(description = "访客匿名标识（注册前用于关联访问上下文）", example = "visitor-abc-001")
    private String visitorId;

    @Schema(description = "来源编码（可为空，空时标记 UNKNOWN_MISSING）", example = "tasting-1212")
    private String sourceCode;

    @Schema(description = "入口类型：HOME / SHARE / ACTIVITY / QRCODE / PRODUCT_ENTRY / GENERAL", example = "QRCODE")
    private String entryType;

    @Schema(description = "商品 SPU 编号", example = "633")
    private Long spuId;

}
