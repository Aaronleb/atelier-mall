package cn.iocoder.yudao.module.trade.controller.admin.referral.vo;

import org.apache.fesod.sheet.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 普通会员推荐全链路 Response VO")
@Data
public class TradeReferralRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "推荐人会员编号")
    @ExcelProperty("推荐人ID")
    private Long referrerUserId;

    @Schema(description = "推荐人昵称")
    @ExcelProperty("推荐人昵称")
    private String referrerNickname;

    @Schema(description = "被推荐人会员编号")
    @ExcelProperty("被推荐人ID")
    private Long inviteeUserId;

    @Schema(description = "被推荐人昵称")
    @ExcelProperty("被推荐人昵称")
    private String inviteeNickname;

    @Schema(description = "推荐入口码")
    @ExcelProperty("推荐入口码")
    private String entryCode;

    @Schema(description = "状态")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "状态名称")
    @ExcelProperty("状态名称")
    private String statusName;

    @Schema(description = "首购订单编号")
    @ExcelProperty("首购订单号")
    private Long firstOrderId;

    @Schema(description = "首购支付金额（分）")
    @ExcelProperty("首购金额(分)")
    private Integer firstOrderPayPrice;

    @Schema(description = "已发放积分")
    @ExcelProperty("已发积分")
    private Integer rewardPoint;

    @Schema(description = "积分发放时间")
    @ExcelProperty("发奖时间")
    private LocalDateTime rewardTime;

    @Schema(description = "积分扣回时间")
    @ExcelProperty("扣回时间")
    private LocalDateTime revokeTime;

    @Schema(description = "规则版本")
    @ExcelProperty("规则版本")
    private Integer ruleVersion;

    @Schema(description = "备注/原因")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "建立时间")
    @ExcelProperty("建立时间")
    private LocalDateTime createTime;

}
