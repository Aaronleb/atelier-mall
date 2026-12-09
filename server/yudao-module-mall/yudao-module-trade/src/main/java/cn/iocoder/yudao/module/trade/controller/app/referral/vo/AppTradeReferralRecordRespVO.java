package cn.iocoder.yudao.module.trade.controller.app.referral.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 普通会员推荐记录 Response VO（仅返回积分状态，严禁返回现金佣金或下级团队字段）
 */
@Schema(description = "用户 APP - 普通会员单层推荐记录 Response VO")
@Data
public class AppTradeReferralRecordRespVO {

    @Schema(description = "推荐记录编号", example = "1")
    private Long id;

    @Schema(description = "被推荐人脱敏昵称", example = "张**")
    private String inviteeNickname;

    @Schema(description = "被推荐人脱敏手机号", example = "138****8000")
    private String inviteeMobile;

    @Schema(description = "推荐入口码", example = "REF1001")
    private String entryCode;

    @Schema(description = "状态码：BOUND_WAIT_FIRST_ORDER/REWARDED/REVOKED/REJECTED")
    private String status;

    @Schema(description = "状态说明", example = "已关联待有效首购")
    private String statusName;

    @Schema(description = "首购订单编号")
    private Long firstOrderId;

    @Schema(description = "已发放积分", example = "50")
    private Integer rewardPoint;

    @Schema(description = "积分发放时间")
    private LocalDateTime rewardTime;

    @Schema(description = "退款扣回时间")
    private LocalDateTime revokeTime;

    @Schema(description = "规则版本", example = "1")
    private Integer ruleVersion;

    @Schema(description = "状态说明/原因")
    private String remark;

    @Schema(description = "关系建立时间")
    private LocalDateTime createTime;

}
