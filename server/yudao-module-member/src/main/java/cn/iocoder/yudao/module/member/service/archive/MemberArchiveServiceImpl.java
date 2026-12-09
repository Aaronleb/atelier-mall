package cn.iocoder.yudao.module.member.service.archive;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.controller.admin.archive.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.archive.MemberFollowRecordDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileAnswerDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileOptionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileQuestionDO;
import cn.iocoder.yudao.module.member.dal.dataobject.source.MemberSourceDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberUserTagDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.archive.MemberFollowRecordMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileAnswerMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileOptionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileQuestionMapper;
import cn.iocoder.yudao.module.member.dal.mysql.source.MemberSourceMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberTagMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberUserTagMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import cn.iocoder.yudao.module.member.dal.mysql.wecom.WecomContactMapper;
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
 * 会员档案 Service 实现类（PRD B03/B04/B05）
 */
@Service
@Validated
@Slf4j
public class MemberArchiveServiceImpl implements MemberArchiveService {

    private static final Integer SOURCE_TYPE_MANUAL = 2;

    @Resource
    private MemberUserMapper memberUserMapper;
    @Resource
    private MemberUserTagMapper memberUserTagMapper;
    @Resource
    private MemberTagMapper memberTagMapper;
    @Resource
    private MemberSourceMapper memberSourceMapper;
    @Resource
    private MemberProfileQuestionMapper questionMapper;
    @Resource
    private MemberProfileOptionMapper optionMapper;
    @Resource
    private MemberProfileAnswerMapper answerMapper;
    @Resource
    private MemberFollowRecordMapper followRecordMapper;
    @Resource
    private WecomContactMapper wecomContactMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignTags(Long userId, List<Long> tagIds) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw exception0(400, "会员不存在");
        }
        if (CollUtil.isEmpty(tagIds)) {
            return;
        }
        List<Long> userTagIds = user.getTagIds() == null ? new ArrayList<>() : new ArrayList<>(user.getTagIds());
        for (Long tagId : tagIds) {
            if (memberTagMapper.selectById(tagId) == null) {
                continue;
            }
            if (memberUserTagMapper.selectByUserIdAndTagId(userId, tagId) == null) {
                if (memberUserTagMapper.restoreTag(userId, tagId) == 0) {
                    memberUserTagMapper.insert(MemberUserTagDO.builder().userId(userId).tagId(tagId)
                            .sourceType(SOURCE_TYPE_MANUAL).build());
                }
            }
            if (!userTagIds.contains(tagId)) {
                userTagIds.add(tagId);
            }
        }
        memberUserMapper.updateById(MemberUserDO.builder().id(userId).tagIds(userTagIds).build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTag(Long userId, Long tagId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw exception0(400, "会员不存在");
        }
        memberUserTagMapper.deleteByUserIdAndTagIds(userId, Collections.singletonList(tagId));
        List<Long> tagIds = user.getTagIds() == null ? new ArrayList<>() : new ArrayList<>(user.getTagIds());
        tagIds.remove(tagId);
        memberUserMapper.updateById(MemberUserDO.builder().id(userId).tagIds(tagIds).build());
    }

    @Override
    public List<MemberArchiveRespVO.Tag> getUserTags(Long userId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null || CollUtil.isEmpty(user.getTagIds())) {
            return Collections.emptyList();
        }
        List<MemberTagDO> tags = memberTagMapper.selectList(MemberTagDO::getId, user.getTagIds());
        Map<Long, Integer> sourceTypeMap = memberUserTagMapper.selectListByUserId(userId).stream()
                .collect(Collectors.toMap(MemberUserTagDO::getTagId, MemberUserTagDO::getSourceType, (a, b) -> a));
        return convertList(tags, tag -> {
            MemberArchiveRespVO.Tag vo = new MemberArchiveRespVO.Tag();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            vo.setSourceType(sourceTypeMap.getOrDefault(tag.getId(), tag.getSourceType()));
            return vo;
        });
    }

    @Override
    public Long addFollow(MemberFollowSaveReqVO reqVO) {
        MemberUserDO user = memberUserMapper.selectById(reqVO.getUserId());
        if (user == null) {
            throw exception0(400, "会员不存在");
        }
        MemberFollowRecordDO record = MemberFollowRecordDO.builder()
                .userId(reqVO.getUserId()).content(reqVO.getContent()).build();
        followRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public List<MemberFollowRecordDO> getFollowList(Long userId) {
        return followRecordMapper.selectListByUserId(userId);
    }

    @Override
    public MemberArchiveRespVO getArchive(Long userId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw exception0(400, "会员不存在");
        }
        MemberArchiveRespVO resp = new MemberArchiveRespVO();
        resp.setId(user.getId());
        resp.setNickname(user.getNickname());
        resp.setMobile(user.getMobile());
        resp.setAvatar(user.getAvatar());
        resp.setCreateTime(user.getCreateTime());
        resp.setStatus(user.getStatus());
        resp.setPoint(user.getPoint());
        // 来源
        if (user.getSourceId() != null) {
            MemberSourceDO source = memberSourceMapper.selectById(user.getSourceId());
            if (source != null) {
                resp.setSourceName(source.getName());
                resp.setSourceType(user.getSourceType());
            }
        }
        // 标签
        resp.setTags(getUserTags(userId));
        // 画像答案
        List<MemberProfileAnswerDO> answers = answerMapper.selectListByUserId(userId);
        if (CollUtil.isNotEmpty(answers)) {
            Map<Long, MemberProfileQuestionDO> questionMap = questionMapper.selectList(MemberProfileQuestionDO::getId,
                            convertList(answers, MemberProfileAnswerDO::getQuestionId)).stream()
                    .collect(Collectors.toMap(MemberProfileQuestionDO::getId, q -> q, (a, b) -> a));
            List<Long> optionIds = new ArrayList<>();
            Map<Long, List<Long>> answerOptionMap = new HashMap<>();
            for (MemberProfileAnswerDO answer : answers) {
                List<Long> ids = parseIds(answer.getOptionIds());
                answerOptionMap.put(answer.getQuestionId(), ids);
                optionIds.addAll(ids);
            }
            Map<Long, String> optionLabelMap = optionIds.isEmpty() ? Collections.emptyMap()
                    : optionMapper.selectList(MemberProfileOptionDO::getId, optionIds).stream()
                    .collect(Collectors.toMap(MemberProfileOptionDO::getId, MemberProfileOptionDO::getLabel, (a, b) -> a));
            List<MemberArchiveRespVO.Answer> answerVOs = new ArrayList<>();
            for (Map.Entry<Long, List<Long>> entry : answerOptionMap.entrySet()) {
                MemberProfileQuestionDO question = questionMap.get(entry.getKey());
                if (question == null) {
                    continue;
                }
                MemberArchiveRespVO.Answer vo = new MemberArchiveRespVO.Answer();
                vo.setQuestion(question.getTitle());
                vo.setOptions(entry.getValue().stream().map(optionLabelMap::get)
                        .filter(Objects::nonNull).collect(Collectors.toList()));
                answerVOs.add(vo);
            }
            resp.setAnswers(answerVOs);
        } else {
            resp.setAnswers(Collections.emptyList());
        }
        // 跟进记录
        List<MemberArchiveRespVO.Follow> followVOs = new ArrayList<>();
        for (MemberFollowRecordDO record : followRecordMapper.selectListByUserId(userId)) {
            MemberArchiveRespVO.Follow follow = new MemberArchiveRespVO.Follow();
            follow.setId(record.getId());
            follow.setContent(record.getContent());
            follow.setCreator(record.getCreator());
            follow.setCreateTime(record.getCreateTime());
            followVOs.add(follow);
        }
        resp.setFollowList(followVOs);
        return resp;
    }

    @Override
    public PageResult<MemberFilterRespVO> filterMembers(MemberFilterReqVO reqVO) {
        List<MemberUserDO> users = filterUsers(reqVO);
        int total = users.size();
        int pageNo = reqVO.getPageNo() == null ? 1 : reqVO.getPageNo();
        int pageSize = reqVO.getPageSize() == null ? 10 : reqVO.getPageSize();
        int from = Math.min((pageNo - 1) * pageSize, total);
        int to = Math.min(from + pageSize, total);
        return new PageResult<>(convertList(users.subList(from, to), this::convertFilterVO), (long) total);
    }

    @Override
    public List<MemberExportVO> getExportList(MemberFilterReqVO reqVO) {
        List<MemberUserDO> users = filterUsers(reqVO);
        List<MemberExportVO> list = new ArrayList<>();
        for (MemberUserDO user : users) {
            MemberFilterRespVO vo = convertFilterVO(user);
            MemberExportVO export = new MemberExportVO();
            export.setId(vo.getId());
            export.setNickname(vo.getNickname());
            export.setMobile(vo.getMobile());
            export.setSourceName(vo.getSourceName());
            export.setCreateTime(vo.getCreateTime());
            export.setTagNames(CollUtil.isEmpty(vo.getTagNames()) ? "" : StrUtil.join(",", vo.getTagNames()));
            export.setProfileAnswers(buildProfileAnswerSummary(user.getId()));
            list.add(export);
        }
        return list;
    }

    /**
     * 按条件筛选会员（数据量较小时内存过滤，生产可按标签表分页优化）
     */
    private List<MemberUserDO> filterUsers(MemberFilterReqVO reqVO) {
        List<MemberUserDO> users = memberUserMapper.selectList(new LambdaQueryWrapperX<MemberUserDO>()
                .eqIfPresent(MemberUserDO::getSourceId, reqVO.getSourceId())
                .geIfPresent(MemberUserDO::getCreateTime, reqVO.getRegisterStart())
                .leIfPresent(MemberUserDO::getCreateTime, reqVO.getRegisterEnd())
                .isNotNull(Boolean.TRUE.equals(reqVO.getHasMobile()), MemberUserDO::getMobile)
                .orderByDesc(MemberUserDO::getId));
        List<Long> tagIds = reqVO.getTagIds();
        List<Long> excludeTagIds = reqVO.getExcludeTagIds();
        if (CollUtil.isEmpty(tagIds) && CollUtil.isEmpty(excludeTagIds)) {
            return users;
        }
        Set<Long> userIds = convertSet(users, MemberUserDO::getId);
        Map<Long, Set<Long>> userTagMap = new HashMap<>();
        for (MemberUserTagDO userTag : memberUserTagMapper.selectList(
                new LambdaQueryWrapperX<MemberUserTagDO>().in(MemberUserTagDO::getUserId, userIds))) {
            userTagMap.computeIfAbsent(userTag.getUserId(), k -> new HashSet<>()).add(userTag.getTagId());
        }
        boolean matchAll = Objects.equals(2, reqVO.getTagMatchType());
        return users.stream().filter(user -> {
            Set<Long> owned = userTagMap.getOrDefault(user.getId(), Collections.emptySet());
            if (CollUtil.isNotEmpty(tagIds)) {
                boolean matched = matchAll ? owned.containsAll(tagIds) : tagIds.stream().anyMatch(owned::contains);
                if (!matched) {
                    return false;
                }
            }
            if (CollUtil.isNotEmpty(excludeTagIds) && excludeTagIds.stream().anyMatch(owned::contains)) {
                return false;
            }
            return true;
        }).collect(Collectors.toList());
    }

    private MemberFilterRespVO convertFilterVO(MemberUserDO user) {
        MemberFilterRespVO vo = new MemberFilterRespVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setMobile(user.getMobile());
        vo.setCreateTime(user.getCreateTime());
        if (user.getSourceId() != null) {
            MemberSourceDO source = memberSourceMapper.selectById(user.getSourceId());
            vo.setSourceName(source != null ? source.getName() : null);
        }
        if (CollUtil.isNotEmpty(user.getTagIds())) {
            vo.setTagNames(convertList(memberTagMapper.selectList(MemberTagDO::getId, user.getTagIds()),
                    MemberTagDO::getName));
        } else {
            vo.setTagNames(Collections.emptyList());
        }
        return vo;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        List<MemberUserDO> users = memberUserMapper.selectList();
        result.put("memberCount", users.size());
        long newMembers7d = users.stream()
                .filter(user -> user.getCreateTime() != null
                        && user.getCreateTime().isAfter(java.time.LocalDateTime.now().minusDays(7)))
                .count();
        result.put("newMembers7d", newMembers7d);
        Set<Long> profileUsers = new HashSet<>();
        for (MemberProfileAnswerDO answer : answerMapper.selectList()) {
            profileUsers.add(answer.getUserId());
        }
        result.put("profileAnsweredMembers", profileUsers.size());
        long wecomLinked = wecomContactMapper.selectList().stream()
                .filter(contact -> Objects.equals(2, contact.getStatus())).count();
        result.put("wecomLinkedMembers", wecomLinked);
        List<Map<String, Object>> bySource = new ArrayList<>();
        Map<Long, Long> sourceCountMap = users.stream()
                .filter(user -> user.getSourceId() != null)
                .collect(Collectors.groupingBy(MemberUserDO::getSourceId, Collectors.counting()));
        for (MemberSourceDO source : memberSourceMapper.selectList()) {
            Map<String, Object> item = new HashMap<>();
            item.put("sourceId", source.getId());
            item.put("sourceName", source.getName());
            item.put("count", sourceCountMap.getOrDefault(source.getId(), 0L));
            bySource.add(item);
        }
        result.put("bySource", bySource);
        result.put("tagCount", memberTagMapper.selectList().size());
        return result;
    }

    /**
     * 将会员画像答案拼成可导出的文本，如：口味偏好:干型、果香型；饮酒频次:偶尔
     */
    private String buildProfileAnswerSummary(Long userId) {
        List<MemberProfileAnswerDO> answers = answerMapper.selectListByUserId(userId);
        if (CollUtil.isEmpty(answers)) {
            return "";
        }
        Map<Long, MemberProfileQuestionDO> questionMap = questionMapper.selectListAll().stream()
                .collect(Collectors.toMap(MemberProfileQuestionDO::getId, q -> q, (a, b) -> a));
        Map<Long, MemberProfileOptionDO> optionMap = optionMapper.selectListByQuestionIds(
                        questionMap.keySet()).stream()
                .collect(Collectors.toMap(MemberProfileOptionDO::getId, o -> o, (a, b) -> a));
        List<String> parts = new ArrayList<>();
        for (MemberProfileAnswerDO answer : answers) {
            MemberProfileQuestionDO question = questionMap.get(answer.getQuestionId());
            if (question == null) {
                continue;
            }
            List<String> labels = new ArrayList<>();
            for (Long optionId : parseIds(answer.getOptionIds())) {
                MemberProfileOptionDO option = optionMap.get(optionId);
                if (option != null) {
                    labels.add(option.getLabel());
                }
            }
            parts.add(question.getTitle() + ":" + StrUtil.join("、", labels));
        }
        return StrUtil.join("；", parts);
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
