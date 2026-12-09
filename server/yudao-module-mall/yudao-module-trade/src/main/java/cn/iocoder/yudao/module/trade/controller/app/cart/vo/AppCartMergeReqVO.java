package cn.iocoder.yudao.module.trade.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 登录前后购物车合并 Request VO")
@Data
public class AppCartMergeReqVO {

    @Schema(description = "待合并的本地/访客购物项列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "待合并购物项不能为空")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {

        @Schema(description = "商品 SKU 编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        @NotNull(message = "商品 SKU 编号不能为空")
        private Long skuId;

        @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "数量不能为空")
        @Min(value = 1, message = "数量必须大于 0")
        private Integer count;

    }

}
