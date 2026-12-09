package cn.iocoder.yudao.module.trade.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "用户 App - 登录前后购物车合并 Response VO")
@Data
public class AppCartMergeRespVO {

    @Schema(description = "成功合并的商品种类数", example = "2")
    private Integer mergedCount;

    @Schema(description = "因库存上限或失效被调整/跳过的提示明细")
    private List<AdjustedItem> adjustedItems = new ArrayList<>();

    @Data
    public static class AdjustedItem {

        @Schema(description = "商品 SKU 编号", example = "1024")
        private Long skuId;

        @Schema(description = "期望合并后数量", example = "10")
        private Integer requestedCount;

        @Schema(description = "实际落库数量", example = "5")
        private Integer actualCount;

        @Schema(description = "调整原因说明", example = "超出当前可购库存，已自动调整为最大可购数量 5 件")
        private String reason;

    }

}
