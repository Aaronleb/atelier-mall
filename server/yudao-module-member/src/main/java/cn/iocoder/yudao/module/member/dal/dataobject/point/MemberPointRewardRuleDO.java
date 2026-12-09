package cn.iocoder.yudao.module.member.dal.dataobject.point;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 会员积分奖励规则 DO（FR-040）
 * <p>
 * 支持按场景配置奖励数量、每人限次、生效时间窗口、启停状态、版本号及变更审计。
 */
@TableName("member_point_reward_rule")
@KeySequence("member_point_reward_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberPointRewardRuleDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 场景代码（租户内唯一），例如 TASK_PROFILE_COMPLETE / REGISTER / SHARE_VIEW
     */
    private String sceneCode;

    /**
     * 场景展示名称
     */
    private String sceneName;

    /**
     * 奖励积分数量（正整数）
     */
    private Integer rewardPoint;

    /**
     * 每人限次（0 表示不限次）
     */
    private Integer perUserLimit;

    /**
     * 是否允许跨场景叠加
     */
    private Boolean stackable;

    /**
     * 生效开始时间（为空表示立即生效）
     */
    private LocalDateTime effectiveStartTime;

    /**
     * 生效结束时间（为空表示长期有效）
     */
    private LocalDateTime effectiveEndTime;

    /**
     * 状态：0 启用 1 停用
     */
    private Integer status;

    /**
     * 规则版本号（每次变更自增，历史业务按发生时版本追溯）
     */
    private Integer version;

    /**
     * 变更审计说明
     */
    private String changeAuditRemark;

}
