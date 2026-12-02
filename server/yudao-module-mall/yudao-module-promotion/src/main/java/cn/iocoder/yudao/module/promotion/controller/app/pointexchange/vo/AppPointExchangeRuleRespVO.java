package cn.iocoder.yudao.module.promotion.controller.app.pointexchange.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 积分兑券规则 Response VO")
@Data
public class AppPointExchangeRuleRespVO {

    private Long id;
    private String couponName;
    private Integer pointCost;
    private Integer perUserLimit;
    @Schema(description = "我已兑换次数")
    private Integer exchangedCount;
    @Schema(description = "是否可兑换")
    private Boolean canExchange;

}
