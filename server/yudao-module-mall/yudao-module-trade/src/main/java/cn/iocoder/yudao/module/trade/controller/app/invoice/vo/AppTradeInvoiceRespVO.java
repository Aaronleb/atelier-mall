package cn.iocoder.yudao.module.trade.controller.app.invoice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 发票 Response VO")
@Data
public class AppTradeInvoiceRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "订单编号", example = "1")
    private Long orderId;
    @Schema(description = "发票类型：1 个人 2 企业", example = "1")
    private Integer type;
    @Schema(description = "发票抬头", example = "张三")
    private String title;
    @Schema(description = "税号", example = "91310000MA1K35Q123")
    private String taxNo;
    @Schema(description = "发票内容", example = "商品明细")
    private String content;
    @Schema(description = "开票金额，单位分", example = "39900")
    private Integer amount;
    @Schema(description = "状态：0 待开票 1 已开票 2 已驳回", example = "0")
    private Integer status;
    @Schema(description = "发票文件地址")
    private String fileUrl;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "审核时间")
    private LocalDateTime auditTime;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
