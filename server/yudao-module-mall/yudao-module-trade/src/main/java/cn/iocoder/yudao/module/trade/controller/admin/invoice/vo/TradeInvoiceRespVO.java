package cn.iocoder.yudao.module.trade.controller.admin.invoice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 发票 Response VO")
@Data
public class TradeInvoiceRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;
    @Schema(description = "用户编号", example = "1")
    private Long userId;
    @Schema(description = "订单编号", example = "1")
    private Long orderId;
    @Schema(description = "发票类型", example = "1")
    private Integer type;
    @Schema(description = "发票抬头", example = "张三")
    private String title;
    @Schema(description = "税号")
    private String taxNo;
    @Schema(description = "发票内容")
    private String content;
    @Schema(description = "金额，单位分", example = "39900")
    private Integer amount;
    @Schema(description = "接收邮箱")
    private String email;
    @Schema(description = "联系手机")
    private String mobile;
    @Schema(description = "状态", example = "0")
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
