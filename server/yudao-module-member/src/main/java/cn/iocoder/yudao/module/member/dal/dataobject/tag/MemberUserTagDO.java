package cn.iocoder.yudao.module.member.dal.dataobject.tag;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会员标签关联 DO（PRD B03）
 */
@TableName("member_user_tag")
@KeySequence("member_user_tag_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberUserTagDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long tagId;
    /**
     * 来源类型：1 自报 2 人工 3 订单行为 4 获客
     */
    private Integer sourceType;

}
