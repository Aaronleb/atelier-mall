package cn.iocoder.yudao.module.member.dal.dataobject.auth;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 会员协议与成年确认留痕 DO（V2 FR-020）
 */
@TableName("member_consent_log")
@KeySequence("member_consent_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberConsentLogDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 会员编号
     */
    private Long userId;

    /**
     * 用户协议版本号（如 V2.0）
     */
    private String agreementVersion;

    /**
     * 隐私政策版本号（如 V2.0）
     */
    private String privacyVersion;

    /**
     * 是否已确认年满 18 周岁
     */
    private Boolean adultConfirmed;

    /**
     * 同意场景：REGISTER / LOGIN / SMS_LOGIN / SOCIAL_LOGIN / MINI_APP / MANUAL
     */
    private String consentScene;

    /**
     * 同意时间
     */
    private LocalDateTime consentTime;

    /**
     * 客户端 IP
     */
    private String ip;

    /**
     * 终端类型
     */
    private Integer terminal;

}
