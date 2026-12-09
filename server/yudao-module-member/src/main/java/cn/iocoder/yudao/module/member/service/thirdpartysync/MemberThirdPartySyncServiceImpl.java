package cn.iocoder.yudao.module.member.service.thirdpartysync;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.member.controller.admin.thirdpartysync.vo.MemberThirdPartySyncPageReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileAnswerDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileOptionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileQuestionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.thirdpartysync.MemberThirdPartySyncLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileAnswerMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileOptionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileQuestionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.thirdpartysync.MemberThirdPartySyncLogMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 第三方资料同步队列 Service 实现（V2 FR-032）
 */
@Service
@Slf4j
public class MemberThirdPartySyncServiceImpl implements MemberThirdPartySyncService {

    @Resource
    private MemberThirdPartySyncLogMapper syncLogMapper;
    @Resource
    private ThirdPartyCrmSyncClient thirdPartyCrmSyncClient;
    @Resource
    private MemberUserMapper memberUserMapper;
    @Resource
    private MemberProfileQuestionMapper questionMapper;
    @Resource
    private MemberProfileOptionMapper optionMapper;
    @Resource
    private MemberProfileAnswerMapper answerMapper;

    @Override
    public MemberThirdPartySyncLogDO enqueueProfileSync(Long userId, String bizEvent, Integer fieldVersion,
                                                        Map<String, Object> allowedFields,
                                                        List<String> missingMappingKeys) {
        if (userId == null) {
            return null;
        }
        try {
            String maskedUserKey = buildMaskedUserKey(userId);
            int version = fieldVersion != null ? fieldVersion : 1;
            String event = StrUtil.blankToDefault(bizEvent, "PROFILE_SAVED");
            String idempotentKey = "CRM_SYNC:" + userId + ":" + event + ":v" + version + ":" + System.currentTimeMillis();

            // 若存在开启同步但未确认目标字段映射的配置，标记为不可重试的映射缺失错误，不擅自同步到错误目标
            if (CollUtil.isNotEmpty(missingMappingKeys)) {
                MemberThirdPartySyncLogDO logDO = MemberThirdPartySyncLogDO.builder()
                        .userId(userId)
                        .maskedUserKey(maskedUserKey)
                        .bizEvent(event)
                        .fieldVersion(version)
                        .payloadSummary(JsonUtils.toJsonString(Map.of("missingMappings", missingMappingKeys)))
                        .syncStatus(DefaultThirdPartyCrmSyncClient.STATUS_NON_RETRYABLE_FAILED)
                        .retryable(false)
                        .retryCount(0)
                        .errorCode("FIELD_MAPPING_MISSING")
                        .errorMsg("字段要求同步但未配置第三方目标字段映射：" + StrUtil.join("、", missingMappingKeys))
                        .idempotentKey(idempotentKey)
                        .lastSyncTime(LocalDateTime.now())
                        .build();
                syncLogMapper.insert(logDO);
                return logDO;
            }

            if (allowedFields == null || allowedFields.isEmpty()) {
                return null;
            }

            ThirdPartyCrmSyncClient.SyncResult result = thirdPartyCrmSyncClient.syncMemberProfile(
                    ThirdPartyCrmSyncClient.SyncRequest.builder()
                            .userId(userId)
                            .maskedUserKey(maskedUserKey)
                            .bizEvent(event)
                            .fieldVersion(version)
                            .idempotentKey(idempotentKey)
                            .fields(allowedFields)
                            .build());

            // 日志仅保留字段键与非敏感值摘要，不落明文敏感值
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("fieldKeys", new ArrayList<>(allowedFields.keySet()));
            summary.put("fieldCount", allowedFields.size());

            MemberThirdPartySyncLogDO logDO = MemberThirdPartySyncLogDO.builder()
                    .userId(userId)
                    .maskedUserKey(maskedUserKey)
                    .bizEvent(event)
                    .fieldVersion(version)
                    .payloadSummary(JsonUtils.toJsonString(summary))
                    .syncStatus(result.getStatus())
                    .retryable(result.isRetryable())
                    .retryCount(0)
                    .errorCode(result.getErrorCode())
                    .errorMsg(result.getErrorMsg())
                    .externalId(result.getExternalId())
                    .idempotentKey(idempotentKey)
                    .lastSyncTime(LocalDateTime.now())
                    .build();
            syncLogMapper.insert(logDO);
            return logDO;
        } catch (Exception ex) {
            // FR-032: 第三方同步任何异常绝不阻断商城资料保存和购物主流程
            log.warn("[enqueueProfileSync] 第三方同步记录异常 userId={}", userId, ex);
            return null;
        }
    }

    @Override
    public MemberThirdPartySyncLogDO retrySync(Long logId) {
        MemberThirdPartySyncLogDO record = syncLogMapper.selectById(logId);
        if (record == null) {
            throw exception(THIRD_PARTY_SYNC_TASK_NOT_EXISTS);
        }
        if (!Boolean.TRUE.equals(record.getRetryable())) {
            throw exception(THIRD_PARTY_SYNC_NOT_RETRYABLE);
        }

        SyncPayload payload = collectUserSyncPayload(record.getUserId());
        ThirdPartyCrmSyncClient.SyncResult result = thirdPartyCrmSyncClient.syncMemberProfile(
                ThirdPartyCrmSyncClient.SyncRequest.builder()
                        .userId(record.getUserId())
                        .maskedUserKey(record.getMaskedUserKey())
                        .bizEvent(record.getBizEvent())
                        .fieldVersion(payload.maxVersion)
                        .idempotentKey(record.getIdempotentKey())
                        .fields(payload.allowedFields)
                        .build());

        int nextRetryCount = (record.getRetryCount() != null ? record.getRetryCount() : 0) + 1;
        MemberThirdPartySyncLogDO update = MemberThirdPartySyncLogDO.builder()
                .id(record.getId())
                .fieldVersion(payload.maxVersion)
                .syncStatus(result.getStatus())
                .retryable(result.isRetryable())
                .retryCount(nextRetryCount)
                .errorCode(result.getErrorCode())
                .errorMsg(result.getErrorMsg())
                .externalId(result.getExternalId())
                .lastSyncTime(LocalDateTime.now())
                .build();
        syncLogMapper.updateById(update);
        return syncLogMapper.selectById(record.getId());
    }

    @Override
    public MemberThirdPartySyncLogDO manualResyncUser(Long userId) {
        if (memberUserMapper.selectById(userId) == null) {
            throw exception(USER_NOT_EXISTS);
        }
        SyncPayload payload = collectUserSyncPayload(userId);
        if (payload.allowedFields.isEmpty() && payload.missingMappingKeys.isEmpty()) {
            // 即使暂无可同步字段，也记录一次明确可追踪的补同步结果
            MemberThirdPartySyncLogDO logDO = MemberThirdPartySyncLogDO.builder()
                    .userId(userId)
                    .maskedUserKey(buildMaskedUserKey(userId))
                    .bizEvent("MANUAL_RESYNC")
                    .fieldVersion(payload.maxVersion)
                    .payloadSummary("{\"fieldKeys\":[],\"fieldCount\":0}")
                    .syncStatus(DefaultThirdPartyCrmSyncClient.STATUS_NON_RETRYABLE_FAILED)
                    .retryable(false)
                    .retryCount(0)
                    .errorCode("NO_SYNCABLE_FIELDS")
                    .errorMsg("该会员当前无已填写且允许同步第三方的资料字段")
                    .idempotentKey("CRM_RESYNC:" + userId + ":" + System.currentTimeMillis())
                    .lastSyncTime(LocalDateTime.now())
                    .build();
            syncLogMapper.insert(logDO);
            return logDO;
        }
        return enqueueProfileSync(userId, "MANUAL_RESYNC", payload.maxVersion,
                payload.allowedFields, payload.missingMappingKeys);
    }

    @Override
    public PageResult<MemberThirdPartySyncLogDO> getSyncLogPage(MemberThirdPartySyncPageReqVO reqVO) {
        return syncLogMapper.selectPage(reqVO);
    }

    private String buildMaskedUserKey(Long userId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null || StrUtil.isBlank(user.getMobile())) {
            return "U#" + userId;
        }
        return "U#" + userId + "/" + DesensitizedUtil.mobilePhone(user.getMobile());
    }

    private SyncPayload collectUserSyncPayload(Long userId) {
        List<MemberProfileQuestionDO> questions = questionMapper.selectListAll();
        Map<Long, MemberProfileQuestionDO> questionMap = questions.stream()
                .collect(Collectors.toMap(MemberProfileQuestionDO::getId, q -> q, (a, b) -> a));
        List<MemberProfileAnswerDO> answers = answerMapper.selectListByUserId(userId);

        Map<String, Object> allowedFields = new LinkedHashMap<>();
        List<String> missingMappings = new ArrayList<>();
        int maxVersion = 1;

        for (MemberProfileAnswerDO answer : answers) {
            MemberProfileQuestionDO q = questionMap.get(answer.getQuestionId());
            if (q == null || !Boolean.TRUE.equals(q.getAllowThirdPartySync())) {
                continue;
            }
            if (q.getFieldVersion() != null && q.getFieldVersion() > maxVersion) {
                maxVersion = q.getFieldVersion();
            }
            if (StrUtil.isBlank(q.getThirdPartyFieldKey())) {
                missingMappings.add(q.getTitle());
                continue;
            }
            List<Long> optionIds = parseIds(answer.getOptionIds());
            List<String> labels = optionIds.isEmpty() ? Collections.emptyList()
                    : optionMapper.selectList(MemberProfileOptionDO::getId, optionIds).stream()
                    .map(MemberProfileOptionDO::getLabel).collect(Collectors.toList());
            allowedFields.put(q.getThirdPartyFieldKey().trim(), labels);
        }
        return new SyncPayload(maxVersion, allowedFields, missingMappings);
    }

    private List<Long> parseIds(String text) {
        if (StrUtil.isBlank(text)) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>();
        for (String id : text.split(",")) {
            if (StrUtil.isNotBlank(id)) {
                ids.add(Long.valueOf(id.trim()));
            }
        }
        return ids;
    }

    private record SyncPayload(int maxVersion, Map<String, Object> allowedFields, List<String> missingMappingKeys) {
    }

}
