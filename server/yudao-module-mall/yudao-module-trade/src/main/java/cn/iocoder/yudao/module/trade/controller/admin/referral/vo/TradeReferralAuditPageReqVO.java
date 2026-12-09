package cn.iocoder.yudao.module.trade.controller.admin.referral.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 推荐异常改绑审计分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class TradeReferralAuditPageReqVO extends PageParam {

    @Schema(description = "推荐记录编号")
    private Long referralId;

    @Schema(description = "被推荐人会员编号")
    private Long inviteeUserId;

    @Schema(description = "操作时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
