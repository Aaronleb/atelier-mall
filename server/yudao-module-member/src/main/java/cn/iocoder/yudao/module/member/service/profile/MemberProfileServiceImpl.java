package cn.iocoder.yudao.module.member.service.profile;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionRespVO;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionSaveReqVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileQuestionnaireRespVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileSubmitReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileAnswerDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileOptionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileQuestionDO;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileAnswerMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileOptionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileQuestionMapper;
import cn.iocoder.yudao.module.member.service.point.MemberPointRewardRuleService;
import cn.iocoder.yudao.module.member.service.thirdpartysync.MemberThirdPartySyncService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.PROFILE_FIELD_IN_USE_CANNOT_DELETE;

/**
 * 会员原始资料采集与字段配置 Service 实现类（V2 FR-030 ~ FR-032）
 * <p>
 * 遵守 V2 Out of Scope：商城仅维护原始资料字段与第三方同步队列，不另建独立标签运营平台。
 */
@Service
@Validated
@Slf4j
public class MemberProfileServiceImpl implements MemberProfileService {

    @Resource
    private MemberProfileQuestionMapper questionMapper;
    @Resource
    private MemberProfileOptionMapper optionMapper;
    @Resource
    private MemberProfileAnswerMapper answerMapper;
    @Resource
    private MemberThirdPartySyncService thirdPartySyncService;
    @Resource
    private MemberPointRewardRuleService pointRewardRuleService;

    @Override
    public AppMemberProfileQuestionnaireRespVO getQuestionnaire(Long userId) {
        List<MemberProfileQuestionDO> questions = questionMapper.selectEnabledList();
        AppMemberProfileQuestionnaireRespVO resp = new AppMemberProfileQuestionnaireRespVO();
        if (questions.isEmpty()) {
            resp.setQuestions(Collections.emptyList());
            resp.setAnswers(Collections.emptyList());
            resp.setAnsweredCount(0);
            resp.setTotalCount(0);
            return resp;
        }
        List<MemberProfileOptionDO> options = optionMapper.selectListByQuestionIds(
                convertSet(questions, MemberProfileQuestionDO::getId));
        Map<Long, List<MemberProfileOptionDO>> optionMap = options.stream()
                .collect(Collectors.groupingBy(MemberProfileOptionDO::getQuestionId));

        List<AppMemberProfileQuestionnaireRespVO.Question> questionVOs = new ArrayList<>();
        for (MemberProfileQuestionDO question : questions) {
            AppMemberProfileQuestionnaireRespVO.Question vo = new AppMemberProfileQuestionnaireRespVO.Question();
            vo.setId(question.getId());
            vo.setTitle(question.getTitle());
            vo.setType(question.getType());
            vo.setStage(question.getStage());
            vo.setPurpose(StrUtil.blankToDefault(question.getPurpose(), "用于了解您的偏好，提供更合适的商品与服务推荐"));
            vo.setCollectEntry(StrUtil.blankToDefault(question.getCollectEntry(), "PROFILE_PAGE"));
            vo.setRequired(Boolean.TRUE.equals(question.getRequired()));
            vo.setAllowThirdPartySync(Boolean.TRUE.equals(question.getAllowThirdPartySync()));

            List<AppMemberProfileQuestionnaireRespVO.Option> optionVOs = new ArrayList<>();
            for (MemberProfileOptionDO option : optionMap.getOrDefault(question.getId(), Collections.emptyList())) {
                if (!Objects.equals(0, option.getStatus())) {
                    continue;
                }
                AppMemberProfileQuestionnaireRespVO.Option o = new AppMemberProfileQuestionnaireRespVO.Option();
                o.setId(option.getId());
                o.setLabel(option.getLabel());
                optionVOs.add(o);
            }
            vo.setOptions(optionVOs);
            questionVOs.add(vo);
        }

        List<MemberProfileAnswerDO> answers = answerMapper.selectListByUserId(userId);
        Set<Long> questionIds = convertSet(questions, MemberProfileQuestionDO::getId);
        List<AppMemberProfileQuestionnaireRespVO.Answer> answerVOs = new ArrayList<>();
        for (MemberProfileAnswerDO answer : answers) {
            if (!questionIds.contains(answer.getQuestionId())) {
                continue;
            }
            AppMemberProfileQuestionnaireRespVO.Answer a = new AppMemberProfileQuestionnaireRespVO.Answer();
            a.setQuestionId(answer.getQuestionId());
            a.setOptionIds(parseIds(answer.getOptionIds()));
            answerVOs.add(a);
        }
        resp.setQuestions(questionVOs);
        resp.setAnswers(answerVOs);
        resp.setAnsweredCount(answerVOs.size());
        resp.setTotalCount(questionVOs.size());
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAnswers(Long userId, AppMemberProfileSubmitReqVO reqVO) {
        if (reqVO == null || CollUtil.isEmpty(reqVO.getAnswers())) {
            // FR-030: 非必要资料允许跳过，空提交不报错
            return;
        }
        List<MemberProfileQuestionDO> questions = questionMapper.selectEnabledList();
        Map<Long, MemberProfileQuestionDO> questionMap = questions.stream()
                .collect(Collectors.toMap(MemberProfileQuestionDO::getId, q -> q, (a, b) -> a));
        List<MemberProfileOptionDO> allOptions = optionMapper.selectListByQuestionIds(questionMap.keySet());
        Map<Long, List<MemberProfileOptionDO>> optionMap = allOptions.stream()
                .collect(Collectors.groupingBy(MemberProfileOptionDO::getQuestionId));

        Map<String, Object> syncFields = new LinkedHashMap<>();
        List<String> missingMappingKeys = new ArrayList<>();
        int maxVersion = 1;

        for (AppMemberProfileSubmitReqVO.Item item : reqVO.getAnswers()) {
            MemberProfileQuestionDO question = questionMap.get(item.getQuestionId());
            if (question == null) {
                continue;
            }
            List<Long> newOptionIds = item.getOptionIds() == null ? Collections.emptyList() : item.getOptionIds();
            List<MemberProfileOptionDO> qOptions = optionMap.getOrDefault(question.getId(), Collections.emptyList());
            Map<Long, MemberProfileOptionDO> validOptionMap = qOptions.stream()
                    .collect(Collectors.toMap(MemberProfileOptionDO::getId, o -> o, (a, b) -> a));
            if (!validOptionMap.keySet().containsAll(newOptionIds)) {
                throw exception0(400, "选项不正确：" + question.getTitle());
            }
            if (Objects.equals(1, question.getType()) && newOptionIds.size() > 1) {
                throw exception0(400, "单选题只能选择一个选项：" + question.getTitle());
            }
            // 保存原始资料答案
            MemberProfileAnswerDO oldAnswer = answerMapper.selectByUserIdAndQuestionId(userId, question.getId());
            String optionIdsText = StrUtil.join(",", newOptionIds);
            if (oldAnswer == null) {
                answerMapper.insert(MemberProfileAnswerDO.builder()
                        .userId(userId)
                        .questionId(question.getId())
                        .optionIds(optionIdsText)
                        .build());
            } else {
                answerMapper.updateById(MemberProfileAnswerDO.builder()
                        .id(oldAnswer.getId())
                        .optionIds(optionIdsText)
                        .build());
            }

            // 收集允许同步第三方的授权字段
            if (Boolean.TRUE.equals(question.getAllowThirdPartySync())) {
                if (question.getFieldVersion() != null && question.getFieldVersion() > maxVersion) {
                    maxVersion = question.getFieldVersion();
                }
                if (StrUtil.isBlank(question.getThirdPartyFieldKey())) {
                    missingMappingKeys.add(question.getTitle());
                } else {
                    List<String> labels = newOptionIds.stream()
                            .map(validOptionMap::get)
                            .filter(Objects::nonNull)
                            .map(MemberProfileOptionDO::getLabel)
                            .collect(Collectors.toList());
                    syncFields.put(question.getThirdPartyFieldKey().trim(), labels);
                }
            }
        }

        // FR-032: 商城原始资料保存成功后，隔离触发第三方同步队列（失败绝不回滚资料保存，不阻断购物）
        if (!syncFields.isEmpty() || !missingMappingKeys.isEmpty()) {
            try {
                thirdPartySyncService.enqueueProfileSync(userId, "PROFILE_SAVED", maxVersion,
                        syncFields, missingMappingKeys);
            } catch (Exception ex) {
                log.warn("[submitAnswers] 触发第三方同步失败（不影响商城资料保存）userId={}", userId, ex);
            }
        }

        // FR-040: 完善资料场景奖励。规则不存在/已停用/已发放时由规则服务内部幂等跳过；
        // 奖励失败不得影响资料保存与购物主流程。
        try {
            List<MemberProfileQuestionDO> enabledQuestions = questionMapper.selectEnabledList();
            if (!enabledQuestions.isEmpty()) {
                Set<Long> answeredQuestionIds = answerMapper.selectListByUserId(userId).stream()
                        .map(MemberProfileAnswerDO::getQuestionId)
                        .collect(Collectors.toSet());
                boolean completed = enabledQuestions.stream()
                        .allMatch(question -> answeredQuestionIds.contains(question.getId()));
                if (completed) {
                    pointRewardRuleService.grantRewardByScene(userId, "TASK_PROFILE_COMPLETE",
                            "profile:" + userId);
                }
            }
        } catch (Exception ex) {
            log.warn("[submitAnswers] 触发完善资料积分奖励失败（不影响资料保存）userId={}", userId, ex);
        }
    }

    @Override
    public Map<Long, List<Long>> getAnswerMap(Long userId) {
        Map<Long, List<Long>> result = new HashMap<>();
        for (MemberProfileAnswerDO answer : answerMapper.selectListByUserId(userId)) {
            result.put(answer.getQuestionId(), parseIds(answer.getOptionIds()));
        }
        return result;
    }

    // ========== 管理后台 ==========

    @Override
    public List<MemberProfileQuestionRespVO> getQuestionList() {
        List<MemberProfileQuestionDO> questions = questionMapper.selectListAll();
        if (questions.isEmpty()) {
            return Collections.emptyList();
        }
        List<MemberProfileOptionDO> options = optionMapper.selectListByQuestionIds(
                convertSet(questions, MemberProfileQuestionDO::getId));
        Map<Long, List<MemberProfileOptionDO>> optionMap = options.stream()
                .collect(Collectors.groupingBy(MemberProfileOptionDO::getQuestionId));
        List<MemberProfileQuestionRespVO> result = new ArrayList<>();
        for (MemberProfileQuestionDO question : questions) {
            MemberProfileQuestionRespVO vo = new MemberProfileQuestionRespVO();
            vo.setId(question.getId());
            vo.setTitle(question.getTitle());
            vo.setType(question.getType());
            vo.setStage(question.getStage());
            vo.setPurpose(question.getPurpose());
            vo.setCollectEntry(StrUtil.blankToDefault(question.getCollectEntry(), "PROFILE_PAGE"));
            vo.setRequired(Boolean.TRUE.equals(question.getRequired()));
            vo.setAllowThirdPartySync(Boolean.TRUE.equals(question.getAllowThirdPartySync()));
            vo.setThirdPartyFieldKey(question.getThirdPartyFieldKey());
            vo.setFieldVersion(question.getFieldVersion() != null ? question.getFieldVersion() : 1);
            vo.setAnswerCount(answerMapper.selectCountByQuestionId(question.getId()));
            vo.setSort(question.getSort());
            vo.setStatus(question.getStatus());

            List<MemberProfileQuestionRespVO.Option> optionVOs = new ArrayList<>();
            for (MemberProfileOptionDO option : optionMap.getOrDefault(question.getId(), Collections.emptyList())) {
                MemberProfileQuestionRespVO.Option o = new MemberProfileQuestionRespVO.Option();
                o.setId(option.getId());
                o.setLabel(option.getLabel());
                o.setTagId(option.getTagId());
                o.setSort(option.getSort());
                o.setStatus(option.getStatus());
                optionVOs.add(o);
            }
            vo.setOptions(optionVOs);
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createQuestion(MemberProfileQuestionSaveReqVO reqVO) {
        MemberProfileQuestionDO question = MemberProfileQuestionDO.builder()
                .title(reqVO.getTitle())
                .type(reqVO.getType())
                .stage(reqVO.getStage() != null ? reqVO.getStage() : 1)
                .purpose(reqVO.getPurpose())
                .collectEntry(StrUtil.blankToDefault(reqVO.getCollectEntry(), "PROFILE_PAGE"))
                .required(Boolean.TRUE.equals(reqVO.getRequired()))
                .allowThirdPartySync(Boolean.TRUE.equals(reqVO.getAllowThirdPartySync()))
                .thirdPartyFieldKey(StrUtil.trimToNull(reqVO.getThirdPartyFieldKey()))
                .fieldVersion(1)
                .sort(reqVO.getSort() != null ? reqVO.getSort() : 0)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : 0)
                .build();
        questionMapper.insert(question);
        insertNewOptions(question.getId(), reqVO.getOptions());
        return question.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestion(MemberProfileQuestionSaveReqVO reqVO) {
        if (reqVO.getId() == null) {
            throw exception0(400, "题目编号不能为空");
        }
        MemberProfileQuestionDO existing = questionMapper.selectById(reqVO.getId());
        if (existing == null) {
            throw exception0(400, "题目不存在");
        }

        long answerCount = answerMapper.selectCountByQuestionId(reqVO.getId());
        if (answerCount > 0) {
            // FR-031 历史兼容保护：已有会员答案时禁止改变题型或删除已有答案引用的选项
            if (reqVO.getType() != null && !Objects.equals(existing.getType(), reqVO.getType())) {
                throw exception(PROFILE_FIELD_IN_USE_CANNOT_DELETE);
            }
            Set<Long> referencedOptionIds = collectReferencedOptionIds(reqVO.getId());
            if (reqVO.getOptions() != null && !referencedOptionIds.isEmpty()) {
                Set<Long> retainedIds = reqVO.getOptions().stream()
                        .map(MemberProfileQuestionSaveReqVO.Option::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                if (!retainedIds.containsAll(referencedOptionIds)) {
                    throw exception(PROFILE_FIELD_IN_USE_CANNOT_DELETE);
                }
            }
        }

        int nextVersion = (existing.getFieldVersion() != null ? existing.getFieldVersion() : 1) + 1;
        questionMapper.updateById(MemberProfileQuestionDO.builder()
                .id(reqVO.getId())
                .title(reqVO.getTitle())
                .type(reqVO.getType())
                .stage(reqVO.getStage() != null ? reqVO.getStage() : existing.getStage())
                .purpose(reqVO.getPurpose())
                .collectEntry(StrUtil.blankToDefault(reqVO.getCollectEntry(), existing.getCollectEntry()))
                .required(reqVO.getRequired() != null ? reqVO.getRequired() : existing.getRequired())
                .allowThirdPartySync(reqVO.getAllowThirdPartySync() != null
                        ? reqVO.getAllowThirdPartySync() : existing.getAllowThirdPartySync())
                .thirdPartyFieldKey(reqVO.getThirdPartyFieldKey() != null
                        ? StrUtil.trimToNull(reqVO.getThirdPartyFieldKey()) : existing.getThirdPartyFieldKey())
                .fieldVersion(nextVersion)
                .sort(reqVO.getSort() != null ? reqVO.getSort() : existing.getSort())
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : existing.getStatus())
                .build());

        if (answerCount == 0) {
            optionMapper.delete(new LambdaQueryWrapperX<MemberProfileOptionDO>()
                    .eq(MemberProfileOptionDO::getQuestionId, reqVO.getId()));
            insertNewOptions(reqVO.getId(), reqVO.getOptions());
        } else if (reqVO.getOptions() != null) {
            // 安全变更：保留已有选项 ID 并更新，追加新选项
            int sort = 0;
            for (MemberProfileQuestionSaveReqVO.Option opt : reqVO.getOptions()) {
                if (StrUtil.isBlank(opt.getLabel())) {
                    continue;
                }
                ++sort;
                if (opt.getId() != null) {
                    optionMapper.updateById(MemberProfileOptionDO.builder()
                            .id(opt.getId())
                            .label(opt.getLabel())
                            .value(opt.getLabel())
                            .sort(opt.getSort() != null ? opt.getSort() : sort)
                            .status(opt.getStatus() != null ? opt.getStatus() : 0)
                            .build());
                } else {
                    optionMapper.insert(MemberProfileOptionDO.builder()
                            .questionId(reqVO.getId())
                            .label(opt.getLabel())
                            .value(opt.getLabel())
                            .sort(opt.getSort() != null ? opt.getSort() : sort)
                            .status(opt.getStatus() != null ? opt.getStatus() : 0)
                            .build());
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteQuestion(Long id) {
        // FR-031 历史兼容保护：已有会员答案时禁止物理删除，强制改用停用方式
        if (answerMapper.selectCountByQuestionId(id) > 0) {
            throw exception(PROFILE_FIELD_IN_USE_CANNOT_DELETE);
        }
        questionMapper.deleteById(id);
        optionMapper.delete(new LambdaQueryWrapperX<MemberProfileOptionDO>()
                .eq(MemberProfileOptionDO::getQuestionId, id));
    }

    private Set<Long> collectReferencedOptionIds(Long questionId) {
        Set<Long> ids = new HashSet<>();
        for (MemberProfileAnswerDO answer : answerMapper.selectListByQuestionId(questionId)) {
            ids.addAll(parseIds(answer.getOptionIds()));
        }
        return ids;
    }

    private void insertNewOptions(Long questionId, List<MemberProfileQuestionSaveReqVO.Option> options) {
        if (CollUtil.isEmpty(options)) {
            return;
        }
        int sort = 0;
        for (MemberProfileQuestionSaveReqVO.Option option : options) {
            if (StrUtil.isBlank(option.getLabel())) {
                continue;
            }
            optionMapper.insert(MemberProfileOptionDO.builder()
                    .questionId(questionId)
                    .label(option.getLabel())
                    .value(option.getLabel())
                    .sort(option.getSort() != null ? option.getSort() : ++sort)
                    .status(option.getStatus() != null ? option.getStatus() : 0)
                    .build());
        }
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

}
