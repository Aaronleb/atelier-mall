package cn.iocoder.yudao.module.member.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 营销执行记录 DO（PRD D03）
 */
@TableName("trade_marketing_record")
@KeySequence("trade_marketing_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long planId;
    private Integer audienceCount;
    private String audienceUserIds;
    private Integer sentCount;
    private Integer feedbackCount;
    private Integer couponTakeCount;
    private Integer orderCount;
    private LocalDateTime executedAt;
    private String remark;

}
