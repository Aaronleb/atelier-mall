package cn.iocoder.yudao.module.trade.dal.dataobject.gift;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * V2 社交送礼操作与异常审计日志 DO
 */
@TableName("trade_gift_audit_log")
@KeySequence("trade_gift_audit_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeGiftAuditLogDO extends BaseDO {

    @TableId
    private Long id;

    private Long giftRecordId;

    private Long orderId;

    /**
     * 动作类型：CLAIM / TIMEOUT / MANUAL_TIMEOUT / MANUAL_CANCEL / REFUND / POINT_GRANT / POINT_REVERSE / POINT_PENDING
     */
    private String actionType;

    private Long operatorId;

    /**
     * SYSTEM / MEMBER / ADMIN
     */
    private String operatorType;

    private String beforeStatus;

    private String afterStatus;

    private String reason;

}
