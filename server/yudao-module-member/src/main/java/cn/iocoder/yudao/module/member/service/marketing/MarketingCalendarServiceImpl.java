package cn.iocoder.yudao.module.member.service.marketing;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.marketing.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.marketing.MarketingPlanDO;
import cn.iocoder.yudao.module.member.dal.dataobject.marketing.MarketingRecordDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberTagDO;
import cn.iocoder.yudao.module.member.dal.dataobject.tag.MemberUserTagDO;
import cn.iocoder.yudao.module.member.dal.mysql.marketing.MarketingPlanMapper;
import cn.iocoder.yudao.module.member.dal.mysql.marketing.MarketingRecordMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberTagMapper;
import cn.iocoder.yudao.module.member.dal.mysql.tag.MemberUserTagMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 营销日历 Service 实现类（PRD D01–D03）
 */
@Service
@Validated
@Slf4j
public class MarketingCalendarServiceImpl implements MarketingCalendarService {

    private static final Integer STATUS_DRAFT = 0;
    private static final Integer STATUS_READY = 1;
    private static final Integer STATUS_EXECUTED = 2;
    private static final DateTimeFormatter[] DATE_FORMATS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/M/d"),
            DateTimeFormatter.ofPattern("yyyy.MM.dd"),
    };

    @Resource
    private MarketingPlanMapper planMapper;
    @Resource
    private MarketingRecordMapper recordMapper;
    @Resource
    private MemberUserTagMapper userTagMapper;
    @Resource
    private MemberTagMapper tagMapper;

    @Override
    public PageResult<MarketingPlanRespVO> getPlanPage(MarketingPlanPageReqVO reqVO) {
        PageResult<MarketingPlanDO> page = planMapper.selectPage(reqVO);
        List<MarketingPlanRespVO> list = new ArrayList<>();
        Map<Long, String> tagNameMap = tagMapper.selectList().stream()
                .collect(Collectors.toMap(MemberTagDO::getId, MemberTagDO::getName, (a, b) -> a));
        for (MarketingPlanDO plan : page.getList()) {
            MarketingPlanRespVO vo = BeanUtils.toBean(plan, MarketingPlanRespVO.class);
            vo.setTargetTagIds(parseIds(plan.getTargetTagIds()));
            vo.setExcludeTagIds(parseIds(plan.getExcludeTagIds()));
            vo.setTargetTagNames(convertList(vo.getTargetTagIds(), tagNameMap::get));
            list.add(vo);
        }
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public Long createPlan(MarketingPlanSaveReqVO reqVO) {
        MarketingPlanDO plan = buildPlan(reqVO);
        planMapper.insert(plan);
        return plan.getId();
    }

    @Override
    public void updatePlan(MarketingPlanSaveReqVO reqVO) {
        if (reqVO.getId() == null || planMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "计划不存在");
        }
        MarketingPlanDO plan = buildPlan(reqVO);
        plan.setId(reqVO.getId());
        planMapper.updateById(plan);
    }

    @Override
    public void deletePlan(Long id) {
        planMapper.deleteById(id);
    }

    @Override
    public MarketingImportResultVO importPlans(MultipartFile file) {
        List<MarketingImportVO> rows;
        try {
            rows = ExcelUtils.read(file, MarketingImportVO.class);
        } catch (IOException e) {
            throw exception0(400, "Excel 解析失败：" + e.getMessage());
        }
        if (CollUtil.isEmpty(rows)) {
            return new MarketingImportResultVO(0, Collections.singletonList("文件内容为空"));
        }
        List<String> errors = new ArrayList<>();
        int success = 0;
        for (int i = 0; i < rows.size(); i++) {
            MarketingImportVO row = rows.get(i);
            int line = i + 2; // 含表头
            if (StrUtil.isBlank(row.getTheme())) {
                errors.add("第 " + line + " 行：主题不能为空");
                continue;
            }
            LocalDate planDate = parseDate(row.getPlanDate());
            if (planDate == null) {
                errors.add("第 " + line + " 行：日期格式不正确（" + row.getPlanDate() + "）");
                continue;
            }
            if (planMapper.selectByDateAndName(planDate, row.getTheme()) != null) {
                errors.add("第 " + line + " 行：重复计划已跳过（" + planDate + " " + row.getTheme() + "）");
                continue;
            }
            // 目标标签：按名称匹配标签
            List<Long> targetTagIds = new ArrayList<>();
            if (StrUtil.isNotBlank(row.getTargetTags())) {
                for (String tagName : row.getTargetTags().split("[,，、]")) {
                    if (StrUtil.isBlank(tagName)) {
                        continue;
                    }
                    MemberTagDO tag = tagMapper.selectOne(MemberTagDO::getName, tagName.trim());
                    if (tag != null) {
                        targetTagIds.add(tag.getId());
                    }
                }
            }
            MarketingPlanDO plan = MarketingPlanDO.builder()
                    .name(row.getTheme()).planDate(planDate).theme(row.getTheme())
                    .channel(row.getChannel()).goods(row.getGoods()).benefit(row.getBenefit())
                    .owner(row.getOwner()).status(STATUS_READY)
                    .targetTagIds(StrUtil.join(",", targetTagIds))
                    .build();
            planMapper.insert(plan);
            success++;
        }
        return new MarketingImportResultVO(success, errors);
    }

    @Override
    public List<Long> previewAudience(List<Long> targetTagIds, List<Long> excludeTagIds, Integer matchType) {
        List<MemberUserTagDO> userTags = userTagMapper.selectList();
        Map<Long, Set<Long>> userTagMap = new HashMap<>();
        for (MemberUserTagDO userTag : userTags) {
            userTagMap.computeIfAbsent(userTag.getUserId(), k -> new HashSet<>()).add(userTag.getTagId());
        }
        boolean matchAll = Objects.equals(2, matchType);
        List<Long> result = new ArrayList<>();
        for (Map.Entry<Long, Set<Long>> entry : userTagMap.entrySet()) {
            Set<Long> owned = entry.getValue();
            if (CollUtil.isNotEmpty(targetTagIds)) {
                boolean matched = matchAll ? owned.containsAll(targetTagIds)
                        : targetTagIds.stream().anyMatch(owned::contains);
                if (!matched) {
                    continue;
                }
            }
            if (CollUtil.isNotEmpty(excludeTagIds) && excludeTagIds.stream().anyMatch(owned::contains)) {
                continue;
            }
            result.add(entry.getKey());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long executePlan(Long planId) {
        MarketingPlanDO plan = planMapper.selectById(planId);
        if (plan == null) {
            throw exception0(400, "计划不存在");
        }
        List<Long> audience = previewAudience(parseIds(plan.getTargetTagIds()),
                parseIds(plan.getExcludeTagIds()), 1);
        MarketingRecordDO record = MarketingRecordDO.builder()
                .planId(planId).audienceCount(audience.size())
                .audienceUserIds(StrUtil.join(",", audience))
                .sentCount(0).feedbackCount(0).couponTakeCount(0).orderCount(0)
                .executedAt(LocalDateTime.now())
                .build();
        recordMapper.insert(record);
        planMapper.updateById(MarketingPlanDO.builder().id(planId).status(STATUS_EXECUTED).build());
        return record.getId();
    }

    @Override
    public PageResult<MarketingRecordDO> getRecordPage(MarketingRecordPageReqVO reqVO) {
        return recordMapper.selectPage(reqVO);
    }

    @Override
    public void updateRecord(MarketingRecordUpdateReqVO reqVO) {
        if (recordMapper.selectById(reqVO.getId()) == null) {
            throw exception0(400, "执行记录不存在");
        }
        recordMapper.updateById(MarketingRecordDO.builder().id(reqVO.getId())
                .sentCount(reqVO.getSentCount()).feedbackCount(reqVO.getFeedbackCount())
                .couponTakeCount(reqVO.getCouponTakeCount()).orderCount(reqVO.getOrderCount())
                .remark(reqVO.getRemark()).build());
    }

    private MarketingPlanDO buildPlan(MarketingPlanSaveReqVO reqVO) {
        return MarketingPlanDO.builder()
                .name(reqVO.getName()).planDate(reqVO.getPlanDate()).theme(reqVO.getTheme())
                .channel(reqVO.getChannel())
                .targetTagIds(StrUtil.join(",", reqVO.getTargetTagIds() == null ? Collections.emptyList() : reqVO.getTargetTagIds()))
                .excludeTagIds(StrUtil.join(",", reqVO.getExcludeTagIds() == null ? Collections.emptyList() : reqVO.getExcludeTagIds()))
                .goods(reqVO.getGoods()).benefit(reqVO.getBenefit()).owner(reqVO.getOwner())
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : STATUS_DRAFT)
                .remark(reqVO.getRemark())
                .build();
    }

    private LocalDate parseDate(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDate.parse(text.trim(), formatter);
            } catch (Exception ignored) {
                // 尝试下一种格式
            }
        }
        return null;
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
