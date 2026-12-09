package cn.iocoder.yudao.module.trade.dal.dataobject.brokerage;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 团长审核/停用/恢复日志 DO
 */
@TableName("trade_captain_apply_log")
@KeySequence("trade_captain_apply_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeCaptainApplyLogDO extends BaseDO {

    @TableId
    private Long id;

    private Long applyId;

    private Long userId;

    private String beforeStatus;

    private String afterStatus;

    private String reason;

    private String operator;

}
