package cn.iocoder.yudao.module.trade.dal.dataobject.referral;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 普通会员单层积分推荐关系 DO
 */
@TableName("trade_member_referral")
@KeySequence("trade_member_referral_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeMemberReferralDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 推荐人会员编号
     */
    private Long referrerUserId;

    /**
     * 被推荐人会员编号（唯一约束保证单层且单次绑定）
     */
    private Long inviteeUserId;

    /**
     * 推荐入口码
     */
    private String entryCode;

    /**
     * 状态：BOUND_WAIT_FIRST_ORDER / REWARDED / REVOKED / REJECTED
     */
    private String status;

    /**
     * 达成有效首购的订单编号
     */
    private Long firstOrderId;

    /**
     * 首购订单支付金额（分）
     */
    private Integer firstOrderPayPrice;

    /**
     * 已发放推荐积分
     */
    private Integer rewardPoint;

    /**
     * 积分发放时间
     */
    private LocalDateTime rewardTime;

    /**
     * 积分扣回时间
     */
    private LocalDateTime revokeTime;

    /**
     * 适用规则版本
     */
    private Integer ruleVersion;

    /**
     * 备注/状态说明
     */
    private String remark;

}
