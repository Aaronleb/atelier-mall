package cn.iocoder.yudao.module.trade.controller.admin.referral.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 推荐异常改绑审计 Response VO")
@Data
public class TradeReferralAuditRespVO {

    @Schema(description = "审计记录编号")
    private Long id;

    @Schema(description = "推荐记录编号")
    private Long referralId;

    @Schema(description = "被推荐人会员编号")
    private Long inviteeUserId;

    @Schema(description = "原推荐人编号")
    private Long oldReferrerUserId;

    @Schema(description = "新推荐人编号")
    private Long newReferrerUserId;

    @Schema(description = "原状态")
    private String oldStatus;

    @Schema(description = "新状态")
    private String newStatus;

    @Schema(description = "变更原因")
    private String reason;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;

}
