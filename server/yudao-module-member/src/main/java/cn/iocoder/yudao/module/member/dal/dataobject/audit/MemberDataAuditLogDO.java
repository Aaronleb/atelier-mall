package cn.iocoder.yudao.module.member.dal.dataobject.audit;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 会员数据导出与敏感操作审计日志 DO（V2 FR-022 / FR-092）
 */
@TableName("member_data_audit_log")
@KeySequence("member_data_audit_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDataAuditLogDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 审计动作：MEMBER_EXPORT / PRODUCT_ENTRY_STATS_EXPORT / MEMBER_STATUS_CHANGE
     */
    private String actionType;

    /**
     * 操作人编号
     */
    private Long operatorId;

    /**
     * 筛选条件 JSON
     */
    private String queryParamsJson;

    /**
     * 导出字段范围（如 MASKED / FULL）
     */
    private String fieldScope;

    /**
     * 影响/导出记录数
     */
    private Integer recordCount;

    /**
     * 结果：SUCCESS / FAILED
     */
    private String resultStatus;

    /**
     * 备注/失败原因
     */
    private String remark;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

}
