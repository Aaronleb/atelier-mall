package cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("promotion_point_exchange_rule")
@KeySequence("promotion_point_exchange_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointExchangeRuleDO extends BaseDO {

    @TableId
    private Long id;
    private Long couponTemplateId;
    private String couponName;
    private Integer pointCost;
    private Integer perUserLimit;
    private Integer sort;
    private Integer status;

}
