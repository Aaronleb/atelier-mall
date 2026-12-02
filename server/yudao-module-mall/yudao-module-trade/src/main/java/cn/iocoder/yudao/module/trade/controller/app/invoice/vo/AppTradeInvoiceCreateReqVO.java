package cn.iocoder.yudao.module.trade.controller.app.invoice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 App - 发票申请 Request VO")
@Data
public class AppTradeInvoiceCreateReqVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

    @Schema(description = "发票类型：1 个人 2 企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "发票类型不能为空")
    private Integer type;

    @Schema(description = "发票抬头", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "发票抬头不能为空")
    private String title;

    @Schema(description = "税号（企业必填）", example = "91310000MA1K35Q123")
    private String taxNo;

    @Schema(description = "发票内容", example = "商品明细")
    private String content;

    @Schema(description = "接收邮箱", example = "a@b.com")
    private String email;

    @Schema(description = "联系手机", example = "13800138000")
    private String mobile;

}
