package cn.iocoder.yudao.module.member.dal.dataobject.point;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会员积分人工调整审计日志 DO（FR-051）
 * <p>
 * 仅追加不修改，完整留痕操作人、会员、变动值、原因、凭证说明与调整前后余额。
 */
@TableName("member_point_manual_adjust_log")
@KeySequence("member_point_manual_adjust_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberPointManualAdjustLogDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 会员编号
     */
    private Long userId;

    /**
     * 变动积分值（正数=增加，负数=扣减）
     */
    private Integer adjustPoint;

    /**
     * 调整前余额
     */
    private Integer beforePoint;

    /**
     * 调整后余额
     */
    private Integer afterPoint;

    /**
     * 调整原因（必填）
     */
    private String reason;

    /**
     * 凭证说明/工单号
     */
    private String voucherDesc;

    /**
     * 操作人编号
     */
    private Long operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 关联的积分流水编号
     */
    private Long pointRecordId;

    /**
     * 调整结果：1 成功 0 失败
     */
    private Integer status;

    /**
     * 失败原因
     */
    private String failReason;

}
