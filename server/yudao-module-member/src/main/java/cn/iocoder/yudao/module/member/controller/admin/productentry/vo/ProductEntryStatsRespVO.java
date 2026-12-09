package cn.iocoder.yudao.module.member.controller.admin.productentry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 商品专属入口效果统计 Response VO（V2 FR-092）")
@Data
public class ProductEntryStatsRespVO {

    @Schema(description = "统计口径说明")
    private String metricDefinition;

    @Schema(description = "统计时区")
    private String timezone;

    @Schema(description = "最近更新时间")
    private LocalDateTime lastUpdatedTime;

    @Schema(description = "各入口效果汇总列表（无数据展示 0，不做推算）")
    private List<EntrySummary> list;

    @Schema(description = "按历史目标商品 SPU 维度的事实明细汇总（支持核对目标变更前后事实）")
    private List<SpuFactBreakdown> spuBreakdown;

    @Data
    public static class EntrySummary {
        private Long entryId;
        private String entryName;
        private String channelCode;
        private Long currentSpuId;
        private String currentSpuName;
        private Long visitCount;
        private Long visitorCount;
        private Long registerCount;
        private Long paidOrderCount;
        /**
         * 支付销售额（分）
         */
        private Long paidAmount;
    }

    @Data
    public static class SpuFactBreakdown {
        private Long entryId;
        private String channelCode;
        /**
         * 事件发生当时的 SPU 编号
         */
        private Long spuId;
        private Long visitCount;
        private Long visitorCount;
        private Long registerCount;
        private Long paidOrderCount;
        private Long paidAmount;
    }

}
