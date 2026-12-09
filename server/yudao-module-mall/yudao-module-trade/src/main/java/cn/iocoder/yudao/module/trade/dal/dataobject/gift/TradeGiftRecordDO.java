package cn.iocoder.yudao.module.trade.dal.dataobject.gift;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * V2 社交送礼记录 DO
 * <p>
 * 显式隔离付款会员（payerUserId）与收礼会员（receiverUserId），并通过 version + giftStatus 原子更新
 * 防止收礼领取与超时取消并发冲突。
 */
@TableName("trade_gift_record")
@KeySequence("trade_gift_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeGiftRecordDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 关联交易订单编号（单笔唯一绑定）
     */
    private Long orderId;

    /**
     * 交易订单流水号
     */
    private String orderNo;

    /**
     * 分享唯一领取令牌
     */
    private String giftToken;

    /**
     * 付款会员编号（送礼人）
     */
    private Long payerUserId;

    /**
     * 收礼会员编号（收礼人，与付款人显式隔离）
     */
    private Long receiverUserId;

    /**
     * 礼物状态：UNPAID / UNCLAIMED / CLAIMED / EXPIRED / CANCELED / REFUNDED
     */
    private String giftStatus;

    /**
     * 祝福语
     */
    private String giftMessage;

    /**
     * 领取有效期截止时间
     */
    private LocalDateTime expireTime;

    /**
     * 实际领取时间
     */
    private LocalDateTime claimTime;

    /**
     * 收礼人收货姓名
     */
    private String receiverName;

    /**
     * 收礼人收货手机号
     */
    private String receiverMobile;

    /**
     * 收礼人收货地区编号
     */
    private Integer receiverAreaId;

    /**
     * 收礼人详细地址
     */
    private String receiverDetailAddress;

    /**
     * 礼赠积分状态：NONE / PENDING_CONFIRM / GRANTED / REVERSED
     */
    private String pointGrantStatus;

    /**
     * 礼赠积分归属规则快照：PAYER / RECEIVER / BOTH / PENDING_CONFIRM
     */
    private String pointOwner;

    /**
     * 礼赠积分规则总额
     */
    private Integer pointAmount;

    /**
     * 已发放给送礼人的积分
     */
    private Integer pointPayerGranted;

    /**
     * 已发放给收礼人的积分
     */
    private Integer pointReceiverGranted;

    /**
     * 乐观锁版本号
     */
    private Integer version;

    /**
     * 备注与异常处理说明
     */
    private String remark;

}
