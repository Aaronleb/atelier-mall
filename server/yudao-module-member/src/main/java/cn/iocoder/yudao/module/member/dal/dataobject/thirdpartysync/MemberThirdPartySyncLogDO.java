package cn.iocoder.yudao.module.member.dal.dataobject.thirdpartysync;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 第三方 CRM / 私域标签平台资料同步日志 DO（V2 FR-032）
 */
@TableName("member_third_party_sync_log")
@KeySequence("member_third_party_sync_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberThirdPartySyncLogDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * 会员编号
     */
    private Long userId;

    /**
     * 会员脱敏标识（如 U#1001/138****8000，不落明文敏感值）
     */
    private String maskedUserKey;

    /**
     * 业务事件：PROFILE_SAVED / MANUAL_RESYNC
     */
    private String bizEvent;

    /**
     * 字段版本号
     */
    private Integer fieldVersion;

    /**
     * 同步字段摘要 JSON（仅字段名与非敏感摘要）
     */
    private String payloadSummary;

    /**
     * 同步状态：PENDING / SUCCESS / RETRYABLE_FAILED / NON_RETRYABLE_FAILED / EXTERNAL_NOT_CONFIGURED
     */
    private String syncStatus;

    /**
     * 是否可重试
     */
    private Boolean retryable;

    /**
     * 已重试次数
     */
    private Integer retryCount;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 异常原因（可重试/不可重试分类说明）
     */
    private String errorMsg;

    /**
     * 第三方返回的外部客户/记录标识
     */
    private String externalId;

    /**
     * 幂等键（避免重复触发造成第三方重复客户）
     */
    private String idempotentKey;

    /**
     * 最近一次同步时间
     */
    private LocalDateTime lastSyncTime;

}
