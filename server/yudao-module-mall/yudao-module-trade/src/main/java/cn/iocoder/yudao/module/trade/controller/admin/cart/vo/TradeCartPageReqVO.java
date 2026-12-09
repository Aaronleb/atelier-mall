package cn.iocoder.yudao.module.trade.controller.admin.cart.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 购物车分页 Request VO")
@Data
public class TradeCartPageReqVO extends PageParam {

    @Schema(description = "会员编号", example = "1")
    private Long userId;

    @Schema(description = "商品 SPU 编号", example = "1")
    private Long spuId;

    @Schema(description = "商品 SKU 编号", example = "1")
    private Long skuId;

    @Schema(description = "是否选中")
    private Boolean selected;

    @Schema(description = "创建时间范围")
    private LocalDateTime[] createTime;

}
