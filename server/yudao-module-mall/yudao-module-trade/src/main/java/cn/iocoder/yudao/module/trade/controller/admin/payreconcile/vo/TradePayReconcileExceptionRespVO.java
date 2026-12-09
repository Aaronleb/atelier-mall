package cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 支付对账异常 Response VO")
@Data
public class TradePayReconcileExceptionRespVO {

    @Schema(description = "异常编号", example = "1")
    private Long id;

    @Schema(description = "交易订单编号", example = "1024")
    private Long orderId;

    @Schema(description = "交易订单流水号", example = "o202612090001")
    private String orderNo;

    @Schema(description = "支付订单编号", example = "2048")
    private Long payOrderId;

    @Schema(description = "异常类型", example = "AMOUNT_MISMATCH")
    private String exceptionType;

    @Schema(description = "交易订单实付金额（分）", example = "10000")
    private Integer orderPayPrice;

    @Schema(description = "支付渠道实收金额（分）", example = "9900")
    private Integer actualPayPrice;

    @Schema(description = "处理状态：0=待处理 1=已核查处理 2=已忽略", example = "0")
    private Integer handleStatus;

    @Schema(description = "处理备注", example = "已核对微信商户流水并退款差额")
    private String handleRemark;

    @Schema(description = "处理人管理员编号", example = "1")
    private Long handlerUserId;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "异常详情说明")
    private String detailMessage;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
