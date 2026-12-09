package cn.iocoder.yudao.module.trade.controller.admin.referral.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 普通会员推荐分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class TradeReferralPageReqVO extends PageParam {

    @Schema(description = "推荐人会员编号")
    private Long referrerUserId;

    @Schema(description = "被推荐人会员编号")
    private Long inviteeUserId;

    @Schema(description = "推荐状态：BOUND_WAIT_FIRST_ORDER/REWARDED/REVOKED/REJECTED")
    private String status;

    @Schema(description = "推荐入口码")
    private String entryCode;

    @Schema(description = "首购订单编号")
    private Long firstOrderId;

    @Schema(description = "建立时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
