package cn.iocoder.yudao.module.member.dal.dataobject.archive;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会员跟进记录 DO（PRD B04）
 */
@TableName("member_follow_record")
@KeySequence("member_follow_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberFollowRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private String content;
    /**
     * 跟进人（运营人员）编号
     */
    private Long operatorId;

}
