package cn.iocoder.yudao.module.member.dal.dataobject.point;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 退款扣回积分不足差额记录 DO（FR-052）
 * <p>
 * 当退款应扣回的奖励积分超过会员当前可用余额时，将余额扣至 0 并在本表记录待补扣差额，
 * 既保证账户余额与流水汇总严格一致，又避免差额被静默丢弃。
 */
@TableName("member_point_deficit_log")
@KeySequence("member_point_deficit_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberPointDeficitLogDO extends BaseDO {

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_RECOVERED = 1;
    public static final int STATUS_WRITTEN_OFF = 2;

    @TableId
    private Long id;

    /**
     * 会员编号
     */
    private Long userId;

    /**
     * 关联订单编号
     */
    private Long orderId;

    /**
     * 关联售后单编号
     */
    private Long afterSaleId;

    /**
     * 业务类型（如 ORDER_GIVE_CANCEL_ITEM / ORDER_GIVE_PARTIAL_REFUND_DEDUCT）
     */
    private Integer bizType;

    /**
     * 幂等键（与本次冲正唯一对应，防重复记录差额）
     */
    private String idempotentKey;

    /**
     * 应扣回积分
     */
    private Integer expectedDeductPoint;

    /**
     * 实际扣回积分
     */
    private Integer actualDeductPoint;

    /**
     * 待补扣差额积分 = expectedDeductPoint - actualDeductPoint
     */
    private Integer deficitPoint;

    /**
     * 状态：0 待补扣 1 已补扣 2 已核销
     */
    private Integer status;

    /**
     * 差额说明
     */
    private String remark;

}
