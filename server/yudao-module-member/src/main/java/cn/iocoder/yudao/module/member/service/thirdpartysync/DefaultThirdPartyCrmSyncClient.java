package cn.iocoder.yudao.module.member.service.thirdpartysync;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 默认第三方 CRM 同步客户端实现（V2 FR-032）
 * <p>
 * 1. 未配置外部 webhookUrl 时，明确返回 EXTERNAL_NOT_CONFIGURED（可重试待联调），绝不伪造成功；
 * 2. 配置 mall.crm.third-party.webhook-url 后，自动通过标准 HTTP POST 转发并按 2xx/4xx/5xx 分类结果。
 */
@Component
@Slf4j
public class DefaultThirdPartyCrmSyncClient implements ThirdPartyCrmSyncClient {

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_RETRYABLE_FAILED = "RETRYABLE_FAILED";
    public static final String STATUS_NON_RETRYABLE_FAILED = "NON_RETRYABLE_FAILED";
    public static final String STATUS_EXTERNAL_NOT_CONFIGURED = "EXTERNAL_NOT_CONFIGURED";

    @Value("${mall.crm.third-party.webhook-url:}")
    private String webhookUrl;

    @Value("${mall.crm.third-party.api-token:}")
    private String apiToken;

    @Value("${mall.crm.third-party.timeout-ms:5000}")
    private long timeoutMs;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    @Override
    public SyncResult syncMemberProfile(SyncRequest request) {
        if (StrUtil.isBlank(webhookUrl)) {
            return SyncResult.builder()
                    .status(STATUS_EXTERNAL_NOT_CONFIGURED)
                    .retryable(true)
                    .errorCode(STATUS_EXTERNAL_NOT_CONFIGURED)
                    .errorMsg("第三方标签/私域平台未配置真实对接地址，已记录待联调补同步（未伪造成功）")
                    .build();
        }
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("idempotentKey", request.getIdempotentKey());
            body.put("maskedUserKey", request.getMaskedUserKey());
            body.put("bizEvent", request.getBizEvent());
            body.put("fieldVersion", request.getFieldVersion());
            body.put("fields", request.getFields());

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl.trim()))
                    .timeout(Duration.ofMillis(Math.max(1000, timeoutMs)))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("X-Idempotent-Key", StrUtil.nullToEmpty(request.getIdempotentKey()))
                    .POST(HttpRequest.BodyPublishers.ofString(JsonUtils.toJsonString(body), StandardCharsets.UTF_8));
            if (StrUtil.isNotBlank(apiToken)) {
                reqBuilder.header("Authorization", "Bearer " + apiToken.trim());
            }

            HttpResponse<String> response = httpClient.send(reqBuilder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int code = response.statusCode();
            if (code >= 200 && code < 300) {
                return SyncResult.builder()
                        .status(STATUS_SUCCESS)
                        .retryable(false)
                        .externalId(StrUtil.maxLength(StrUtil.nullToEmpty(response.body()), 120))
                        .build();
            }
            if (code >= 400 && code < 500) {
                return SyncResult.builder()
                        .status(STATUS_NON_RETRYABLE_FAILED)
                        .retryable(false)
                        .errorCode("HTTP_" + code)
                        .errorMsg("第三方返回客户端/权限或映射错误（HTTP " + code + "），请修正映射或权限后补同步")
                        .build();
            }
            return SyncResult.builder()
                    .status(STATUS_RETRYABLE_FAILED)
                    .retryable(true)
                    .errorCode("HTTP_" + code)
                    .errorMsg("第三方服务暂不可用（HTTP " + code + "），支持重试")
                    .build();
        } catch (Exception ex) {
            log.warn("[syncMemberProfile] 第三方同步调用异常 idempotentKey={}", request.getIdempotentKey(), ex);
            return SyncResult.builder()
                    .status(STATUS_RETRYABLE_FAILED)
                    .retryable(true)
                    .errorCode("NETWORK_ERROR")
                    .errorMsg("第三方调用超时或网络异常：" + StrUtil.maxLength(ex.getMessage(), 180))
                    .build();
        }
    }

}
