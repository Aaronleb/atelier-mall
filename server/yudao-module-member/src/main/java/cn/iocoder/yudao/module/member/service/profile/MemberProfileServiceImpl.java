package cn.iocoder.yudao.module.member.service.profile;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionRespVO;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionSaveReqVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileQuestionnaireRespVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileSubmitReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileAnswerDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileOptionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileQuestionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagGroupDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberUserTagDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileAnswerMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileOptionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileQuestionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberTagGroupMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberTagMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberUserTagMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 动态画像 Service 实现类（PRD B02）
 */
@Service
@Validated
@Slf4j
public class MemberProfileServiceImpl implements MemberProfileService {

    private static final Integer SOURCE_TYPE_PROFILE = 1;
    private static final String PROFILE_TAG_GROUP_NAME = "画像标签";

    @Resource
    private MemberProfileQuestionMapper questionMapper;
    @Resource
    private MemberProfileOptionMapper optionMapper;
    @Resource
    private MemberProfileAnswerMapper answerMapper;
    @Resource
    private MemberTagMapper tagMapper;
    @Resource
    private MemberTagGroupMapper tagGroupMapper;
    @Resource
    private MemberUserTagMapper userTagMapper;
    @Resource
    private MemberUserMapper userMapper;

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
        List<MemberProfileOptionDO> options = optionMapper.selectListByQuestionIds(convertSet(questions, MemberProfileQuestionDO::getId));
        Map<Long, List<MemberProfileOptionDO>> optionMap = options.stream()
                .collect(Collectors.groupingBy(MemberProfileOptionDO::getQuestionId));
        // 题目
        List<AppMemberProfileQuestionnaireRespVO.Question> questionVOs = new ArrayList<>();
        for (MemberProfileQuestionDO question : questions) {
            AppMemberProfileQuestionnaireRespVO.Question vo = new AppMemberProfileQuestionnaireRespVO.Question();
            vo.setId(question.getId());
            vo.setTitle(question.getTitle());
            vo.setType(question.getType());
            vo.setStage(question.getStage());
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
        // 答案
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
        if (CollUtil.isEmpty(reqVO.getAnswers())) {
            return;
        }
        List<MemberProfileQuestionDO> questions = questionMapper.selectEnabledList();
        Map<Long, MemberProfileQuestionDO> questionMap = questions.stream()
                .collect(Collectors.toMap(MemberProfileQuestionDO::getId, q -> q, (a, b) -> a));
        List<MemberProfileOptionDO> allOptions = optionMapper.selectListByQuestionIds(questionMap.keySet());
        Map<Long, List<MemberProfileOptionDO>> optionMap = allOptions.stream()
                .collect(Collectors.groupingBy(MemberProfileOptionDO::getQuestionId));

        for (AppMemberProfileSubmitReqVO.Item item : reqVO.getAnswers()) {
            MemberProfileQuestionDO question = questionMap.get(item.getQuestionId());
            if (question == null) {
                continue;
            }
            List<Long> newOptionIds = item.getOptionIds() == null ? Collections.emptyList() : item.getOptionIds();
            // 校验选项归属
            Set<Long> validOptionIds = convertSet(optionMap.getOrDefault(question.getId(), Collections.emptyList()),
                    MemberProfileOptionDO::getId);
            if (!validOptionIds.containsAll(newOptionIds)) {
                throw exception0(400, "选项不正确：" + question.getTitle());
            }
            if (Objects.equals(1, question.getType()) && newOptionIds.size() > 1) {
                throw exception0(400, "单选题只能选择一个选项：" + question.getTitle());
            }
            // 旧答案
            MemberProfileAnswerDO oldAnswer = answerMapper.selectByUserIdAndQuestionId(userId, question.getId());
            List<Long> oldOptionIds = oldAnswer != null ? parseIds(oldAnswer.getOptionIds()) : Collections.emptyList();
            // 同步标签
            syncQuestionTags(userId, questionMap, optionMap, question.getId(), oldOptionIds, newOptionIds);
            // 保存答案
            String optionIdsText = StrUtil.join(",", newOptionIds);
            if (oldAnswer == null) {
                answerMapper.insert(MemberProfileAnswerDO.builder().userId(userId)
                        .questionId(question.getId()).optionIds(optionIdsText).build());
            } else {
                answerMapper.updateById(MemberProfileAnswerDO.builder().id(oldAnswer.getId())
                        .optionIds(optionIdsText).build());
            }
        }
    }

    /**
     * 同步某道题的标签：移除旧选项中不再选中的标签，添加新选中的标签
     */
    private void syncQuestionTags(Long userId, Map<Long, MemberProfileQuestionDO> questionMap,
                                  Map<Long, List<MemberProfileOptionDO>> optionMap, Long questionId,
                                  List<Long> oldOptionIds, List<Long> newOptionIds) {
        Map<Long, MemberProfileOptionDO> options = optionMap.getOrDefault(questionId, Collections.emptyList())
                .stream().collect(Collectors.toMap(MemberProfileOptionDO::getId, o -> o, (a, b) -> a));
        List<Long> oldTagIds = oldOptionIds.stream().map(options::get).filter(Objects::nonNull)
                .map(MemberProfileOptionDO::getTagId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Long> newTagIds = newOptionIds.stream().map(options::get).filter(Objects::nonNull)
                .map(MemberProfileOptionDO::getTagId).filter(Objects::nonNull).collect(Collectors.toList());
        // 需要移除的：旧标签中不在新集合
        List<Long> removeTagIds = oldTagIds.stream().filter(tagId -> !newTagIds.contains(tagId)).collect(Collectors.toList());
        // 需要新增的：新标签中不在旧集合
        List<Long> addTagIds = newTagIds.stream().filter(tagId -> !oldTagIds.contains(tagId)).collect(Collectors.toList());
        if (!removeTagIds.isEmpty()) {
            userTagMapper.deleteByUserIdAndTagIds(userId, removeTagIds);
        }
        for (Long tagId : addTagIds) {
            if (userTagMapper.selectByUserIdAndTagId(userId, tagId) != null) {
                continue;
            }
            // 优先恢复软删除的关联，避免 uk_user_tag 唯一键冲突
            if (userTagMapper.restoreTag(userId, tagId) > 0) {
                continue;
            }
            userTagMapper.insert(MemberUserTagDO.builder().userId(userId).tagId(tagId)
                    .sourceType(SOURCE_TYPE_PROFILE).build());
        }
        // 同步 member_user.tag_ids 聚合字段
        MemberUserDO user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        List<Long> tagIds = user.getTagIds() == null ? new ArrayList<>() : new ArrayList<>(user.getTagIds());
        tagIds.removeAll(removeTagIds);
        for (Long tagId : addTagIds) {
            if (!tagIds.contains(tagId)) {
                tagIds.add(tagId);
            }
        }
        userMapper.updateById(MemberUserDO.builder().id(userId).tagIds(tagIds).build());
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
        List<MemberProfileOptionDO> options = optionMapper.selectListByQuestionIds(convertSet(questions, MemberProfileQuestionDO::getId));
        Map<Long, List<MemberProfileOptionDO>> optionMap = options.stream()
                .collect(Collectors.groupingBy(MemberProfileOptionDO::getQuestionId));
        List<MemberProfileQuestionRespVO> result = new ArrayList<>();
        for (MemberProfileQuestionDO question : questions) {
            MemberProfileQuestionRespVO vo = new MemberProfileQuestionRespVO();
            vo.setId(question.getId());
            vo.setTitle(question.getTitle());
            vo.setType(question.getType());
            vo.setStage(question.getStage());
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
                .title(reqVO.getTitle()).type(reqVO.getType())
                .stage(reqVO.getStage() != null ? reqVO.getStage() : 1)
                .sort(reqVO.getSort() != null ? reqVO.getSort() : 0)
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : 0)
                .build();
        questionMapper.insert(question);
        saveOptions(question.getId(), reqVO.getOptions());
        return question.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestion(MemberProfileQuestionSaveReqVO reqVO) {
        if (reqVO.getId() == null || questionMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "题目不存在");
        }
        questionMapper.updateById(MemberProfileQuestionDO.builder().id(reqVO.getId())
                .title(reqVO.getTitle()).type(reqVO.getType())
                .stage(reqVO.getStage()).sort(reqVO.getSort()).status(reqVO.getStatus())
                .build());
        // 先清理旧选项，再重建（题目选项变化不再保留旧选项）
        optionMapper.delete(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MemberProfileOptionDO>()
                .eq(MemberProfileOptionDO::getQuestionId, reqVO.getId()));
        saveOptions(reqVO.getId(), reqVO.getOptions());
    }

    @Override
    public void deleteQuestion(Long id) {
        questionMapper.deleteById(id);
        optionMapper.delete(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MemberProfileOptionDO>()
                .eq(MemberProfileOptionDO::getQuestionId, id));
    }

    private void saveOptions(Long questionId, List<MemberProfileQuestionSaveReqVO.Option> options) {
        if (CollUtil.isEmpty(options)) {
            return;
        }
        int sort = 0;
        for (MemberProfileQuestionSaveReqVO.Option option : options) {
            if (StrUtil.isBlank(option.getLabel())) {
                continue;
            }
            Long tagId = findOrCreateTag(option.getLabel());
            optionMapper.insert(MemberProfileOptionDO.builder()
                    .questionId(questionId).label(option.getLabel()).value(option.getLabel())
                    .tagId(tagId).sort(option.getSort() != null ? option.getSort() : ++sort)
                    .status(option.getStatus() != null ? option.getStatus() : 0)
                    .build());
        }
    }

    /**
     * 根据选项文案获取/创建画像标签
     */
    private Long findOrCreateTag(String label) {
        MemberTagDO tag = tagMapper.selectOne(MemberTagDO::getName, label);
        if (tag != null) {
            return tag.getId();
        }
        MemberTagGroupDO group = tagGroupMapper.selectOne(MemberTagGroupDO::getName, PROFILE_TAG_GROUP_NAME);
        MemberTagDO newTag = MemberTagDO.builder().name(label)
                .groupId(group != null ? group.getId() : null)
                .sourceType(SOURCE_TYPE_PROFILE).status(0).sort(0).build();
        tagMapper.insert(newTag);
        return newTag.getId();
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
