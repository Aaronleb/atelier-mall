package cn.iocoder.yudao.module.promotion.dal.dataobject.pointexchange;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("promotion_point_exchange_record")
@KeySequence("promotion_point_exchange_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointExchangeRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long ruleId;
    private Long couponId;
    private Long couponTemplateId;
    private Integer pointCost;

}
