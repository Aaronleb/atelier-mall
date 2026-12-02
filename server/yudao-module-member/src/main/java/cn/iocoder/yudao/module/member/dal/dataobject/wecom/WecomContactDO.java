package cn.iocoder.yudao.module.member.dal.dataobject.wecom;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("member_wecom_contact")
@KeySequence("member_wecom_contact_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WecomContactDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private String externalUserid;
    private String followUserId;
    /**
     * 状态：0 未添加 1 待核对 2 已关联 3 同步失败
     */
    private Integer status;
    private LocalDateTime lastSyncTime;
    private String remark;

}
