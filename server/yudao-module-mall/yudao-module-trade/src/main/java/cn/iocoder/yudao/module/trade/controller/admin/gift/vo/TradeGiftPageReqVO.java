package cn.iocoder.yudao.module.trade.controller.admin.gift.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 礼赠订单分页 Request VO（支持送礼人/收礼人双维度筛选）")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TradeGiftPageReqVO extends PageParam {

    @Schema(description = "送礼人（付款会员）编号", example = "1024")
    private Long payerUserId;

    @Schema(description = "收礼人（收礼会员）编号", example = "2048")
    private Long receiverUserId;

    @Schema(description = "关联交易订单编号", example = "1001")
    private Long orderId;

    @Schema(description = "交易订单流水号", example = "20261209")
    private String orderNo;

    @Schema(description = "礼赠状态：UNPAID/UNCLAIMED/CLAIMED/EXPIRED/CANCELED/REFUNDED", example = "UNCLAIMED")
    private String giftStatus;

    @Schema(description = "礼赠积分状态：NONE/PENDING_CONFIRM/GRANTED/REVERSED", example = "PENDING_CONFIRM")
    private String pointGrantStatus;

    @Schema(description = "创建时间范围")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
