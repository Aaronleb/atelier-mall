package cn.iocoder.yudao.module.trade.dal.dataobject.task;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 任务奖励领取记录 DO
 */
@TableName("trade_task_record")
@KeySequence("trade_task_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeTaskRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long taskId;
    private Integer taskType;
    /**
     * 已发放的优惠券编号，逗号分隔
     */
    private String rewardCouponIds;
    private Integer rewardPoint;
    private LocalDateTime claimTime;

}
