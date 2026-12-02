package cn.iocoder.yudao.module.member.dal.dataobject.wecom;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("member_wecom_config")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WecomConfigDO extends BaseDO {

    @TableId
    private Long id;
    private Boolean enabled;
    private String corpid;
    private String agentId;
    private String secret;
    private Boolean syncTags;

}
