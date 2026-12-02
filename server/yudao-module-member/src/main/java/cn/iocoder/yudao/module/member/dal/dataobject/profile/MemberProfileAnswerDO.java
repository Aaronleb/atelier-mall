package cn.iocoder.yudao.module.member.dal.dataobject.profile;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 画像答案 DO（PRD B02）
 */
@TableName("member_profile_answer")
@KeySequence("member_profile_answer_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileAnswerDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long questionId;
    /**
     * 选项编号，逗号分隔
     */
    private String optionIds;

}
