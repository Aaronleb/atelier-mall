package cn.iocoder.yudao.module.trade.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 店铺配置保存 Request VO")
@Data
public class TradeShopConfigSaveReqVO {

    @Schema(description = "是否开启闪屏", example = "true")
    private Boolean splashEnabled;
    @Schema(description = "闪屏图片")
    private String splashImage;
    @Schema(description = "闪屏故事内容")
    private String splashStory;
    @Schema(description = "品牌故事")
    private String brandStory;
    @Schema(description = "搜索热词，逗号分隔")
    private String searchHotWords;
    @Schema(description = "客服二维码")
    private String kefuQrcode;
    @Schema(description = "企业微信客服号")
    private String kefuWecom;

}
