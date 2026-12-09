package cn.iocoder.yudao.module.trade.dal.dataobject.brokerage;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 团长申请与身份审核 DO（FR-080）
 */
@TableName("trade_captain_apply")
@KeySequence("trade_captain_apply_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeCaptainApplyDO extends BaseDO {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_DISABLED = "DISABLED";

    @TableId
    private Long id;

    /**
     * 申请人会员编号
     */
    private Long userId;

    /**
     * 审核状态：PENDING / APPROVED / REJECTED / DISABLED
     */
    private String applyStatus;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 联系方式
     */
    private String contactInfo;

    /**
     * 申请说明
     */
    private String applyReason;

    /**
     * 同意的团长协议版本
     */
    private String agreementVersion;

    /**
     * 审核/停用/恢复原因
     */
    private String auditReason;

    /**
     * 审核人
     */
    private String auditor;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 乐观锁版本号（防并发重复审核）
     */
    private Integer version;

}
