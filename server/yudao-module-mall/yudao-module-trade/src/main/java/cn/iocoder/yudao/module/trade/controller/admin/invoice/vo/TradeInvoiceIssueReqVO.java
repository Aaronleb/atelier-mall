package cn.iocoder.yudao.module.trade.controller.admin.invoice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 发票开票 Request VO")
@Data
public class TradeInvoiceIssueReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "编号不能为空")
    private Long id;

    @Schema(description = "发票文件地址", example = "http://...")
    private String fileUrl;

    @Schema(description = "备注")
    private String remark;

}
