package cn.iocoder.yudao.module.member.dal.dataobject.tag;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 标签组 DO（PRD B03）
 */
@TableName("member_tag_group")
@KeySequence("member_tag_group_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberTagGroupDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    /**
     * 默认来源类型：1 自报 2 人工 3 订单行为 4 获客
     */
    private Integer sourceType;
    private Integer sort;
    private Integer status;

}
