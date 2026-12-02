package cn.iocoder.yudao.module.trade.dal.dataobject.task;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 任务奖励配置 DO
 */
@TableName("trade_task_config")
@KeySequence("trade_task_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeTaskConfigDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 任务类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.trade.enums.task.TradeTaskTypeEnum}
     */
    private Integer type;
    private String name;
    private String description;
    /**
     * 权重：越大越靠前
     */
    private Integer weight;
    /**
     * 状态：0 启用 1 停用
     */
    private Integer status;
    /**
     * 条件值
     */
    private Integer conditionValue;
    /**
     * 奖励优惠券模板编号，逗号分隔
     */
    private String rewardCouponTemplateIds;
    /**
     * 奖励积分
     */
    private Integer rewardPoint;

}
