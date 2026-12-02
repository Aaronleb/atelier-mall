package cn.iocoder.yudao.module.member.dal.dataobject.profile;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 画像选项 DO（PRD B02）
 */
@TableName("member_profile_option")
@KeySequence("member_profile_option_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileOptionDO extends BaseDO {

    @TableId
    private Long id;
    private Long questionId;
    private String label;
    private String value;
    private Long tagId;
    private Integer sort;
    private Integer status;

}
