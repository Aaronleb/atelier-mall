package cn.iocoder.yudao.module.member.dal.dataobject.point;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 会员积分周期预算 DO（FR-051）
 * <p>
 * 控制积分发放规模，支持预警阈值与超预算策略（WARN_AND_RECORD / BLOCK）。
 */
@TableName("member_point_budget")
@KeySequence("member_point_budget_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberPointBudgetDO extends BaseDO {

    public static final String POLICY_WARN_AND_RECORD = "WARN_AND_RECORD";
    public static final String POLICY_BLOCK = "BLOCK";

    @TableId
    private Long id;

    /**
     * 预算名称
     */
    private String budgetName;

    /**
     * 统计周期类型：MONTHLY / QUARTERLY / YEARLY / CUSTOM
     */
    private String periodType;

    /**
     * 周期标识，例如 2026-12 / 2026-Q4
     */
    private String periodKey;

    /**
     * 周期开始时间
     */
    private LocalDateTime startTime;

    /**
     * 周期结束时间
     */
    private LocalDateTime endTime;

    /**
     * 周期总额度（积分）
     */
    private Integer totalBudget;

    /**
     * 已使用额度（积分）
     */
    private Integer usedBudget;

    /**
     * 预警阈值百分比（例如 80 表示使用达到 80% 触发预警）
     */
    private Integer warnThresholdPercent;

    /**
     * 超预算策略：WARN_AND_RECORD / BLOCK
     */
    private String exceedPolicy;

    /**
     * 状态：0 启用 1 停用
     */
    private Integer status;

    /**
     * 是否已触发预警/超预算
     */
    private Boolean warnTriggered;

    /**
     * 触发超预算次数
     */
    private Integer exceedCount;

    /**
     * 最近预警时间
     */
    private LocalDateTime lastWarnTime;

    /**
     * 备注与变更说明
     */
    private String remark;

}
