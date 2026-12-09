package cn.iocoder.yudao.module.member.service.source;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourcePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceSaveReqVO;
import cn.iocoder.yudao.module.member.controller.admin.source.vo.MemberSourceVisitLogPageReqVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitReqVO;
import cn.iocoder.yudao.module.member.controller.app.source.vo.AppMemberSourceVisitRespVO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceVisitLogDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.source.MemberSourceMapper;
import cn.iocoder.yudao.module.member.dal.mysql.source.MemberSourceVisitLogMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import cn.iocoder.yudao.module.member.enums.source.SourceRecognizeStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;

/**
 * 客户来源 Service 实现类（PRD B01 + V2 FR-021 首次/最近/无法识别与注册前补关联）
 */
@Service
@Validated
@Slf4j
public class MemberSourceServiceImpl implements MemberSourceService {

    private static final Integer SOURCE_TYPE_AUTO = 1;
    private static final Integer BIND_STATUS_UNBOUND = 0;
    private static final Integer BIND_STATUS_BOUND = 1;

    @Resource
    private MemberSourceMapper memberSourceMapper;
    @Resource
    private MemberSourceVisitLogMapper visitLogMapper;
    @Resource
    private MemberUserMapper memberUserMapper;

    @Override
    public PageResult<MemberSourceDO> getSourcePage(MemberSourcePageReqVO reqVO) {
        return memberSourceMapper.selectPage(reqVO);
    }

    @Override
    public List<MemberSourceDO> getSourceList() {
        return memberSourceMapper.selectListByStatus(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSource(MemberSourceSaveReqVO reqVO) {
        MemberSourceDO source = buildSource(reqVO);
        if (StrUtil.isBlank(source.getCode())) {
            source.setCode("src-" + RandomUtil.randomString(8));
        }
        validateCodeUnique(null, source.getCode());
        memberSourceMapper.insert(source);
        return source.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSource(MemberSourceSaveReqVO reqVO) {
        if (reqVO.getId() == null || memberSourceMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "来源不存在");
        }
        MemberSourceDO source = buildSource(reqVO);
        source.setId(reqVO.getId());
        if (StrUtil.isNotBlank(source.getCode())) {
            validateCodeUnique(reqVO.getId(), source.getCode());
        }
        memberSourceMapper.updateById(source);
    }

    @Override
    public void deleteSource(Long id) {
        memberSourceMapper.deleteById(id);
    }

    @Override
    public PageResult<MemberSourceVisitLogDO> getVisitLogPage(MemberSourceVisitLogPageReqVO reqVO) {
        return visitLogMapper.selectPage(reqVO);
    }

    @Override
    public List<MemberSourceVisitLogDO> getUserVisitLogs(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return visitLogMapper.selectListByUserId(userId);
    }

    @Override
    public List<MemberSourceDO> getEnabledSourceList() {
        return memberSourceMapper.selectListByStatus(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberSourceDO reportSource(Long userId, String code) {
        AppMemberSourceVisitReqVO reqVO = new AppMemberSourceVisitReqVO();
        reqVO.setSourceCode(code);
        reqVO.setEntryType("GENERAL");
        AppMemberSourceVisitRespVO resp = recordVisit(reqVO, userId, null, null);
        if (!Objects.equals(SourceRecognizeStatusEnum.RECOGNIZED.getCode(), resp.getRecognizeStatus())) {
            throw exception0(400, StrUtil.blankToDefault(resp.getUnknownReason(), "来源无法识别"));
        }
        return memberSourceMapper.selectById(resp.getFirstSourceId() != null ? resp.getFirstSourceId() : resp.getSourceId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppMemberSourceVisitRespVO recordVisit(AppMemberSourceVisitReqVO reqVO, Long userId,
                                                  String ip, Integer terminal) {
        LocalDateTime now = LocalDateTime.now();
        String rawCode = reqVO != null ? StrUtil.trimToNull(reqVO.getSourceCode()) : null;
        String entryType = (reqVO != null && StrUtil.isNotBlank(reqVO.getEntryType()))
                ? reqVO.getEntryType().trim().toUpperCase() : "GENERAL";
        String visitorId = (reqVO != null && StrUtil.isNotBlank(reqVO.getVisitorId()))
                ? reqVO.getVisitorId().trim() : null;
        Long spuId = reqVO != null ? reqVO.getSpuId() : null;

        RecognizeResult recognized = recognizeSource(rawCode, now);

        MemberSourceVisitLogDO logDO = MemberSourceVisitLogDO.builder()
                .visitorId(visitorId)
                .userId(userId)
                .sourceId(recognized.source != null ? recognized.source.getId() : null)
                .sourceCode(rawCode)
                .entryType(entryType)
                .spuId(spuId)
                .recognizeStatus(recognized.status.getCode())
                .unknownReason(recognized.reason)
                .bindStatus(userId != null ? BIND_STATUS_BOUND : BIND_STATUS_UNBOUND)
                .visitTime(now)
                .ip(ip)
                .terminal(terminal)
                .build();
        visitLogMapper.insert(logDO);

        MemberUserDO updatedUser = null;
        if (userId != null) {
            updatedUser = applyAttributionToUser(userId, recognized, now);
        }

        AppMemberSourceVisitRespVO resp = new AppMemberSourceVisitRespVO();
        resp.setVisitLogId(logDO.getId());
        resp.setVisitorId(visitorId);
        resp.setUserId(userId);
        resp.setSourceId(recognized.source != null ? recognized.source.getId() : null);
        resp.setSourceCode(recognized.source != null ? recognized.source.getCode() : rawCode);
        resp.setSourceName(recognized.source != null ? recognized.source.getName() : null);
        resp.setRecognizeStatus(recognized.status.getCode());
        resp.setUnknownReason(recognized.reason);
        resp.setVisitTime(now);
        if (updatedUser != null) {
            resp.setFirstSourceId(updatedUser.getSourceId());
            resp.setFirstSourceCode(updatedUser.getFirstSourceCode());
            resp.setLastSourceId(updatedUser.getLastSourceId());
            resp.setLastSourceCode(updatedUser.getLastSourceCode());
        }
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPreRegisterVisits(Long userId, String visitorId, String registerIp) {
        if (userId == null) {
            return;
        }
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            return;
        }

        List<MemberSourceVisitLogDO> logs = Collections.emptyList();
        if (StrUtil.isNotBlank(visitorId)) {
            logs = visitLogMapper.selectUnboundByVisitorId(visitorId.trim());
        } else if (StrUtil.isNotBlank(registerIp)) {
            logs = visitLogMapper.selectUnboundByIpSince(registerIp, LocalDateTime.now().minusMinutes(30));
        }

        if (CollUtil.isEmpty(logs)) {
            // 无任何可识别来源访问上下文：明确标记为 UNKNOWN_MISSING，绝不伪造为自然流量
            if (user.getSourceId() == null && StrUtil.isBlank(user.getSourceUnknownReason())) {
                memberUserMapper.updateById(MemberUserDO.builder()
                        .id(userId)
                        .sourceUnknownReason(SourceRecognizeStatusEnum.UNKNOWN_MISSING.getCode())
                        .build());
            }
            return;
        }

        MemberSourceVisitLogDO firstRecognized = null;
        MemberSourceVisitLogDO lastRecognized = null;
        MemberSourceVisitLogDO lastUnknown = null;

        for (MemberSourceVisitLogDO visit : logs) {
            // 补关联访问记录到会员
            visitLogMapper.updateById(MemberSourceVisitLogDO.builder()
                    .id(visit.getId())
                    .userId(userId)
                    .bindStatus(BIND_STATUS_BOUND)
                    .build());
            if (Objects.equals(SourceRecognizeStatusEnum.RECOGNIZED.getCode(), visit.getRecognizeStatus())
                    && visit.getSourceId() != null) {
                if (firstRecognized == null) {
                    firstRecognized = visit;
                }
                lastRecognized = visit;
            } else {
                lastUnknown = visit;
            }
        }

        MemberUserDO.MemberUserDOBuilder updateBuilder = MemberUserDO.builder().id(userId);
        boolean needUpdate = false;

        // 首次来源：仅在会员尚无首次来源时写入，永不覆盖
        if (user.getSourceId() == null && firstRecognized != null) {
            updateBuilder.sourceId(firstRecognized.getSourceId())
                    .firstSourceCode(firstRecognized.getSourceCode())
                    .sourceType(SOURCE_TYPE_AUTO)
                    .sourceScene(firstRecognized.getSourceCode())
                    .sourceUnknownReason("");
            needUpdate = true;
        }
        // 最近一次有效来源：始终更新为最新一次可识别访问
        if (lastRecognized != null) {
            updateBuilder.lastSourceId(lastRecognized.getSourceId())
                    .lastSourceCode(lastRecognized.getSourceCode())
                    .lastSourceTime(lastRecognized.getVisitTime() != null ? lastRecognized.getVisitTime() : LocalDateTime.now());
            needUpdate = true;
        } else if (user.getSourceId() == null && lastUnknown != null) {
            // 访问存在但均不可识别，记录对应未知原因
            updateBuilder.sourceUnknownReason(lastUnknown.getRecognizeStatus());
            needUpdate = true;
        }

        if (needUpdate) {
            memberUserMapper.updateById(updateBuilder.build());
        }
    }

    @Override
    public MemberSourceDO getUserSource(Long userId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null || user.getSourceId() == null) {
            return null;
        }
        return memberSourceMapper.selectById(user.getSourceId());
    }

    private MemberUserDO applyAttributionToUser(Long userId, RecognizeResult recognized, LocalDateTime now) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        if (recognized.status == SourceRecognizeStatusEnum.RECOGNIZED && recognized.source != null) {
            MemberSourceDO src = recognized.source;
            MemberUserDO.MemberUserDOBuilder builder = MemberUserDO.builder()
                    .id(userId)
                    .lastSourceId(src.getId())
                    .lastSourceCode(src.getCode())
                    .lastSourceTime(now);
            // 首次来源永不覆盖
            if (user.getSourceId() == null) {
                builder.sourceId(src.getId())
                        .firstSourceCode(src.getCode())
                        .sourceType(SOURCE_TYPE_AUTO)
                        .sourceScene(src.getCode())
                        .sourceUnknownReason("");
            }
            memberUserMapper.updateById(builder.build());
            return memberUserMapper.selectById(userId);
        } else {
            // 无法识别：若尚无首次来源，记录未知原因，不伪造自然流量；已有首次来源则保留原首次与最近有效来源
            if (user.getSourceId() == null) {
                memberUserMapper.updateById(MemberUserDO.builder()
                        .id(userId)
                        .sourceUnknownReason(recognized.status.getCode())
                        .build());
                return memberUserMapper.selectById(userId);
            }
            return user;
        }
    }

    private RecognizeResult recognizeSource(String rawCode, LocalDateTime now) {
        if (StrUtil.isBlank(rawCode)) {
            return new RecognizeResult(null, SourceRecognizeStatusEnum.UNKNOWN_MISSING, "未携带来源编码");
        }
        MemberSourceDO source = memberSourceMapper.selectByCode(rawCode);
        if (source == null) {
            try {
                source = memberSourceMapper.selectById(Long.valueOf(rawCode));
            } catch (NumberFormatException ignored) {
                // ignore
            }
        }
        if (source == null) {
            return new RecognizeResult(null, SourceRecognizeStatusEnum.UNKNOWN_INVALID, "来源编码不存在或无法识别");
        }
        if (!Objects.equals(0, source.getStatus())) {
            return new RecognizeResult(source, SourceRecognizeStatusEnum.UNKNOWN_DISABLED, "该来源已停用");
        }
        if (source.getStartTime() != null && now.isBefore(source.getStartTime())) {
            return new RecognizeResult(source, SourceRecognizeStatusEnum.UNKNOWN_DISABLED, "该来源活动尚未开始");
        }
        if (source.getEndTime() != null && now.isAfter(source.getEndTime())) {
            return new RecognizeResult(source, SourceRecognizeStatusEnum.UNKNOWN_DISABLED, "该来源活动已过期");
        }
        return new RecognizeResult(source, SourceRecognizeStatusEnum.RECOGNIZED, null);
    }

    private MemberSourceDO buildSource(MemberSourceSaveReqVO reqVO) {
        return MemberSourceDO.builder()
                .name(reqVO.getName()).code(reqVO.getCode()).type(reqVO.getType())
                .description(reqVO.getDescription()).startTime(reqVO.getStartTime())
                .endTime(reqVO.getEndTime())
                .sort(reqVO.getSort() != null ? reqVO.getSort() : 0)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : 0)
                .build();
    }

    private void validateCodeUnique(Long id, String code) {
        MemberSourceDO source = memberSourceMapper.selectByCode(code);
        if (source != null && !Objects.equals(source.getId(), id)) {
            throw exception0(400, "专属码已存在");
        }
    }

    private record RecognizeResult(MemberSourceDO source, SourceRecognizeStatusEnum status, String reason) {
    }

}
