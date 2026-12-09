package cn.iocoder.yudao.module.trade.controller.app.referral.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 普通会员个人推荐入口信息（仅展示积分推荐规则与状态，严禁包含现金佣金或下级团队字段）
 */
@Schema(description = "用户 APP - 普通会员个人推荐入口 Response VO")
@Data
public class AppTradeReferralEntryRespVO {

    @Schema(description = "个人推荐码", example = "REF1001")
    private String entryCode;

    @Schema(description = "分享小程序路径", example = "/pages/index/index?refCode=REF1001")
    private String sharePath;

    @Schema(description = "是否仅单层推荐", example = "true")
    private Boolean singleLayerOnly;

    @Schema(description = "有效首购最低支付金额（分）", example = "100")
    private Integer minFirstOrderCent;

    @Schema(description = "每笔有效首购奖励积分", example = "50")
    private Integer rewardPoint;

    @Schema(description = "当前规则版本", example = "1")
    private Integer ruleVersion;

    @Schema(description = "规则说明文案")
    private String ruleSummary;

    @Schema(description = "已关联好友总数", example = "3")
    private Long totalInvitedCount;

    @Schema(description = "已获奖励总积分", example = "100")
    private Integer totalRewardPoint;

}
