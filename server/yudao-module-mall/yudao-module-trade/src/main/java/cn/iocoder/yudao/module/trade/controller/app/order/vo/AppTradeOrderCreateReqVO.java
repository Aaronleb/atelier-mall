package cn.iocoder.yudao.module.trade.controller.app.order.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;

@Schema(description = "用户 App - 交易订单创建 Request VO")
@Data
public class AppTradeOrderCreateReqVO extends AppTradeOrderSettlementReqVO {

    @Schema(description = "备注", example = "这个是我的订单哟")
    private String remark;

    @Schema(description = "是否已成年确认（酒类商城必须为 true）", example = "true")
    private Boolean adultConfirmed;

    @Schema(description = "是否礼赠订单", example = "false")
    private Boolean giftFlag;

    @Schema(description = "赠言", example = "祝你生日快乐")
    private String giftMessage;

    @Schema(description = "收礼人手机号", example = "13800138000")
    private String giftRecipientMobile;

    @AssertTrue(message = "配送方式不能为空")
    @JsonIgnore
    public boolean isDeliveryTypeNotNull() {
        return getDeliveryType() != null;
    }

}
