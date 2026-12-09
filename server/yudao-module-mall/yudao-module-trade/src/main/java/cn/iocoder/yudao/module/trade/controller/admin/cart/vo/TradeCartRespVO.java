package cn.iocoder.yudao.module.trade.controller.admin.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 购物车 Response VO")
@Data
public class TradeCartRespVO {

    @Schema(description = "购物车编号")
    private Long id;

    @Schema(description = "会员编号")
    private Long userId;

    @Schema(description = "会员昵称")
    private String userNickname;

    @Schema(description = "商品 SPU 编号")
    private Long spuId;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "商品 SKU 编号")
    private Long skuId;

    @Schema(description = "规格属性")
    private List<String> skuProperties;

    @Schema(description = "购买数量")
    private Integer count;

    @Schema(description = "是否选中")
    private Boolean selected;

    @Schema(description = "加入时间")
    private LocalDateTime createTime;

}
