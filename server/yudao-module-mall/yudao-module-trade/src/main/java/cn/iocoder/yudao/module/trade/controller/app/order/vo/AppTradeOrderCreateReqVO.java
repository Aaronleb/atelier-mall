package cn.iocoder.yudao.module.trade.controller.app.order.vo;

import cn.iocoder.yudao.framework.common.validation.Mobile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

@Schema(description = "用户 App - 交易订单创建 Request VO")
@Data
public class AppTradeOrderCreateReqVO extends AppTradeOrderSettlementReqVO {

    @Schema(description = "备注", example = "这个是我的订单哟")
    private String remark;

    @Schema(description = "是否已成年确认（酒类商城必须为 true）", example = "true")
    private Boolean adultConfirmed;

    @Schema(description = "是否礼赠订单", example = "false")
    private Boolean giftFlag;

    @Schema(description = "赠言（最多 200 个字符，与 trade_order.gift_message 字段长度一致）", example = "祝你生日快乐")
    @Size(max = 200, message = "祝福语长度不能超过 200 个字符")
    private String giftMessage;

    @Schema(description = "收礼人手机号", example = "13800138000")
    @Mobile(message = "收礼人手机号格式不正确")
    @Size(max = 20, message = "收礼人手机号长度不能超过 20 个字符")
    private String giftRecipientMobile;

    @Schema(description = "客户端幂等请求键（防止重复点击创建相同订单）", example = "idem-20261209-abc123")
    private String idempotentKey;

    @Schema(description = "前端展示的预期实付金额（分，可选，用于提交前二次价格校验）", example = "10000")
    private Integer expectedPayPrice;

    @AssertTrue(message = "配送方式不能为空")
    @JsonIgnore
    public boolean isDeliveryTypeNotNull() {
        return getDeliveryType() != null;
    }

}
