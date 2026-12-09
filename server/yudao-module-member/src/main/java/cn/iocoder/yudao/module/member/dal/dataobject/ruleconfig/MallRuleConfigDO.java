package cn.iocoder.yudao.module.member.dal.dataobject.ruleconfig;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * V2 OQ 规则配置中心 DO（Wave 0 冻结契约）
 * <p>
 * 集中托管 PRD V2 待确认业务规则（OQ-005 至 OQ-017），支持冻结开关与版本追溯，
 * 避免未确认规则被硬编码或擅自发放资金/积分。
 */
@TableName("mall_v2_rule_config")
@KeySequence("mall_v2_rule_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallRuleConfigDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 规则唯一键，例如 oq008.point.rate、oq011.gift.point_owner
     */
    private String ruleKey;

    /**
     * 所属 PRD 待确认编号，例如 OQ-008
     */
    private String oqCode;

    /**
     * 所属模块，例如 point / gift / referral / captain / source / compliance
     */
    private String moduleName;

    /**
     * 规则展示名称
     */
    private String ruleName;

    /**
     * JSON 格式配置内容
     */
    private String ruleValueJson;

    /**
     * 是否已由甲方书面冻结确认（false 时资金/积分发放走安全拦截或待确认态）
     */
    private Boolean frozen;

    /**
     * 是否允许前台匿名/会员读取用于规则说明展示
     */
    private Boolean publicVisible;

    /**
     * 规则版本号（每次变更自增）
     */
    private Integer version;

    /**
     * 说明/变更原因
     */
    private String remark;

}
