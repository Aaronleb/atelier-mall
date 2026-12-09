package cn.iocoder.yudao.module.trade.controller.admin.payreconcile.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 支付对账异常分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TradePayReconcileExceptionPageReqVO extends PageParam {

    @Schema(description = "交易订单编号", example = "1024")
    private Long orderId;

    @Schema(description = "交易订单号", example = "o202612090001")
    private String orderNo;

    @Schema(description = "支付订单编号", example = "2048")
    private Long payOrderId;

    @Schema(description = "异常类型", example = "AMOUNT_MISMATCH")
    private String exceptionType;

    @Schema(description = "处理状态：0=待处理 1=已核查处理 2=已忽略", example = "0")
    private Integer handleStatus;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
