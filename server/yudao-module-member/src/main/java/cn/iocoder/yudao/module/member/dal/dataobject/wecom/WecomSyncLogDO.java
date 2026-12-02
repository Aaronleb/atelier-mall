package cn.iocoder.yudao.module.member.dal.dataobject.wecom;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("member_wecom_sync_log")
@KeySequence("member_wecom_sync_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WecomSyncLogDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 类型：1 标签同步 2 身份关联
     */
    private Integer type;
    private Long userId;
    private String detail;
    /**
     * 0 成功 1 失败
     */
    private Integer status;

}
