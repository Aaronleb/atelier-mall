package cn.iocoder.yudao.module.member.dal.dataobject.source;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 客户来源 DO（PRD B01）
 */
@TableName("member_source")
@KeySequence("member_source_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberSourceDO extends BaseDO {

    @TableId
    private Long id;
    private String name;
    /**
     * 专属码，用于生成专属入口
     */
    private String code;
    /**
     * 来源类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.member.enums.source.MemberSourceTypeEnum}
     */
    private Integer type;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer sort;
    /**
     * 状态：0 启用 1 停用
     */
    private Integer status;

}
