package cn.iocoder.yudao.module.trade.controller.app.referral.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 APP - 建立普通会员推荐关系 Request VO")
@Data
public class AppTradeReferralBindReqVO {

    @Schema(description = "推荐入口码，例如 REF1001", example = "REF1001")
    private String entryCode;

    @Schema(description = "推荐人会员编号（可选，与 entryCode 二选一）", example = "1")
    private Long referrerUserId;

}
