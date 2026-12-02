package cn.iocoder.yudao.module.member.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 营销日历计划 DO（PRD D01）
 */
@TableName("trade_marketing_plan")
@KeySequence("trade_marketing_plan_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingPlanDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    private LocalDate planDate;
    private String theme;
    private String channel;
    private String targetTagIds;
    private String excludeTagIds;
    private String goods;
    private String benefit;
    private String owner;
    /**
     * 状态：0 草稿 1 已就绪 2 已执行
     */
    private Integer status;
    private String remark;

}
