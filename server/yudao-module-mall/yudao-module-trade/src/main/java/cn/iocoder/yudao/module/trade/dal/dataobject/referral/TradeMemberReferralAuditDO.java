package cn.iocoder.yudao.module.trade.dal.dataobject.referral;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 普通会员推荐异常改绑审计 DO
 */
@TableName("trade_member_referral_audit")
@KeySequence("trade_member_referral_audit_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeMemberReferralAuditDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 推荐关系编号
     */
    private Long referralId;

    /**
     * 被推荐人会员编号
     */
    private Long inviteeUserId;

    /**
     * 原推荐人会员编号
     */
    private Long oldReferrerUserId;

    /**
     * 新推荐人会员编号
     */
    private Long newReferrerUserId;

    /**
     * 变更前状态
     */
    private String oldStatus;

    /**
     * 变更后状态
     */
    private String newStatus;

    /**
     * 改绑/调整原因
     */
    private String reason;

    /**
     * 操作人
     */
    private String operator;

}
