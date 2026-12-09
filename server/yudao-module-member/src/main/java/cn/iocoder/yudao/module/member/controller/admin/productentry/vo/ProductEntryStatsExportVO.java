package cn.iocoder.yudao.module.member.controller.admin.productentry.vo;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

@Data
@ExcelIgnoreUnannotated
public class ProductEntryStatsExportVO {

    @ExcelProperty("入口编号")
    private Long entryId;

    @ExcelProperty("入口名称")
    private String entryName;

    @ExcelProperty("渠道码")
    private String channelCode;

    @ExcelProperty("当前目标SPU")
    private Long currentSpuId;

    @ExcelProperty("访问次数")
    private Long visitCount;

    @ExcelProperty("访问人数")
    private Long visitorCount;

    @ExcelProperty("注册会员数")
    private Long registerCount;

    @ExcelProperty("支付订单数")
    private Long paidOrderCount;

    @ExcelProperty("销售额(元)")
    private String paidAmountYuan;

    @ExcelProperty("统计口径")
    private String metricDefinition;

    @ExcelProperty("最近更新时间")
    private String lastUpdatedTime;

}
