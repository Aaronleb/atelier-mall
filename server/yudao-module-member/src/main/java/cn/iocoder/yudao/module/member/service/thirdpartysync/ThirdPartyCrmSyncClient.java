package cn.iocoder.yudao.module.member.service.thirdpartysync;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 第三方 CRM / 私域标签平台同步客户端接口（V2 FR-032）
 * <p>
 * 默认实现绝不伪造真实同步成功；支持 Wave 3 切换真实第三方 Webhook / HTTP 适配器。
 */
public interface ThirdPartyCrmSyncClient {

    SyncResult syncMemberProfile(SyncRequest request);

    @Data
    @Builder
    class SyncRequest {
        private Long userId;
        private String maskedUserKey;
        private String bizEvent;
        private Integer fieldVersion;
        private String idempotentKey;
        private Map<String, Object> fields;
    }

    @Data
    @Builder
    class SyncResult {
        /**
         * 状态：SUCCESS / RETRYABLE_FAILED / NON_RETRYABLE_FAILED / EXTERNAL_NOT_CONFIGURED
         */
        private String status;
        private boolean retryable;
        private String errorCode;
        private String errorMsg;
        private String externalId;
    }

}
