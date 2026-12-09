package cn.iocoder.yudao.module.member.dal.dataobject.profile;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会员原始资料字段 / 题目 DO（PRD B02 + V2 FR-030 / FR-031）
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
    /**
     * 用途说明（向会员展示填写目的与使用范围）
     */
    private String purpose;
    /**
     * 采集入口：PROFILE_PAGE / POST_REGISTER / POST_ORDER / ALL
     */
    private String collectEntry;
    /**
     * 是否必填（默认 false，非必要资料允许跳过）
     */
    private Boolean required;
    /**
     * 是否允许同步至第三方平台（默认 false）
     */
    private Boolean allowThirdPartySync;
    /**
     * 第三方目标字段映射键
     */
    private String thirdPartyFieldKey;
    /**
     * 字段版本号（安全变更递增）
     */
    private Integer fieldVersion;
    private Integer sort;
    private Integer status;

}
