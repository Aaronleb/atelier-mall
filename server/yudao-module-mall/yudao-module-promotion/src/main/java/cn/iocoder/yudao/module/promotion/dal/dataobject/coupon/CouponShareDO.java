package cn.iocoder.yudao.module.promotion.dal.dataobject.coupon;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("promotion_coupon_share")
@KeySequence("promotion_coupon_share_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponShareDO extends BaseDO {

    @TableId
    private Long id;
    private Long templateId;
    private Long userId;
    private String token;
    private Integer maxCount;
    private Integer takenCount;
    private LocalDateTime expireTime;
    private Integer status;

}
