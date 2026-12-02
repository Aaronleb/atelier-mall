package cn.iocoder.yudao.module.member.dal.dataobject.profile;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 画像题目 DO（PRD B02）
 */
@TableName("member_profile_question")
@KeySequence("member_profile_question_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberProfileQuestionDO extends BaseDO {

    @TableId
    private Long id;
    private String title;
    /**
     * 类型：1 单选 2 多选
     */
    private Integer type;
    /**
     * 阶段：1 核心 2 更多
     */
    private Integer stage;
    private Integer sort;
    private Integer status;

}
