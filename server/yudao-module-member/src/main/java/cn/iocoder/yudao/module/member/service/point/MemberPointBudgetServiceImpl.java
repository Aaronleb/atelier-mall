package cn.iocoder.yudao.module.member.service.point;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointBudgetDO;
import cn.iocoder.yudao.module.member.dal.mysql.point.MemberPointBudgetMapper;
import cn.iocoder.yudao.module.member.service.ruleconfig.MallRuleConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.POINT_BUDGET_NOT_EXISTS;

/**
 * 会员积分周期预算 Service 实现（FR-051）
 */
@Slf4j
@Service
@Validated
public class MemberPointBudgetServiceImpl implements MemberPointBudgetService {

    private static final String RULE_KEY_BUDGET_POLICY = "oq010.point.budget_policy";

    @Resource
    private MemberPointBudgetMapper memberPointBudgetMapper;

    @Resource
    private MallRuleConfigService mallRuleConfigService;

    @Override
    public Long createBudget(MemberPointBudgetDO budget) {
        if (budget.getUsedBudget() == null) {
            budget.setUsedBudget(0);
        }
        if (budget.getWarnThresholdPercent() == null) {
            budget.setWarnThresholdPercent(resolveDefaultWarnPercent());
        }
        if (StrUtil.isBlank(budget.getExceedPolicy())) {
            budget.setExceedPolicy(resolveDefaultExceedPolicy());
        }
        if (budget.getStatus() == null) {
            budget.setStatus(0);
        }
        if (budget.getWarnTriggered() == null) {
            budget.setWarnTriggered(false);
        }
        if (budget.getExceedCount() == null) {
            budget.setExceedCount(0);
        }
        memberPointBudgetMapper.insert(budget);
        return budget.getId();
    }

    @Override
    public void updateBudget(MemberPointBudgetDO budget) {
        MemberPointBudgetDO existing = validateBudgetExists(budget.getId());
        MemberPointBudgetDO update = MemberPointBudgetDO.builder()
                .id(existing.getId())
                .budgetName(StrUtil.blankToDefault(budget.getBudgetName(), existing.getBudgetName()))
                .periodType(StrUtil.blankToDefault(budget.getPeriodType(), existing.getPeriodType()))
                .periodKey(StrUtil.blankToDefault(budget.getPeriodKey(), existing.getPeriodKey()))
                .startTime(ObjectUtil.defaultIfNull(budget.getStartTime(), existing.getStartTime()))
                .endTime(ObjectUtil.defaultIfNull(budget.getEndTime(), existing.getEndTime()))
                .totalBudget(ObjectUtil.defaultIfNull(budget.getTotalBudget(), existing.getTotalBudget()))
                .warnThresholdPercent(ObjectUtil.defaultIfNull(budget.getWarnThresholdPercent(), existing.getWarnThresholdPercent()))
                .exceedPolicy(StrUtil.blankToDefault(budget.getExceedPolicy(), existing.getExceedPolicy()))
                .status(ObjectUtil.defaultIfNull(budget.getStatus(), existing.getStatus()))
                .remark(budget.getRemark())
                .build();
        memberPointBudgetMapper.updateById(update);
    }

    @Override
    public void updateBudgetStatus(Long id, Integer status, String remark) {
        validateBudgetExists(id);
        MemberPointBudgetDO update = MemberPointBudgetDO.builder()
                .id(id)
                .status(status)
                .remark(remark)
                .build();
        memberPointBudgetMapper.updateById(update);
    }

    @Override
    public void deleteBudget(Long id) {
        validateBudgetExists(id);
        memberPointBudgetMapper.deleteById(id);
    }

    @Override
    public MemberPointBudgetDO getBudget(Long id) {
        return memberPointBudgetMapper.selectById(id);
    }

    @Override
    public PageResult<MemberPointBudgetDO> getBudgetPage(PageParam pageParam, String periodType,
                                                         String periodKey, Integer status) {
        return memberPointBudgetMapper.selectPage(pageParam, periodType, periodKey, status);
    }

    @Override
    public MemberPointBudgetDO getActiveBudget() {
        List<MemberPointBudgetDO> activeList = memberPointBudgetMapper.selectActiveBudgets(LocalDateTime.now());
        return CollUtil.isEmpty(activeList) ? null : activeList.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkAndConsumeBudget(Integer point, String bizDesc) {
        if (point == null || point <= 0) {
            return true;
        }
        MemberPointBudgetDO active = getActiveBudget();
        if (active == null || active.getTotalBudget() == null || active.getTotalBudget() <= 0) {
            return true;
        }

        int currentUsed = ObjectUtil.defaultIfNull(active.getUsedBudget(), 0);
        int total = active.getTotalBudget();
        int afterUsed = currentUsed + point;
        int warnPercent = ObjectUtil.defaultIfNull(active.getWarnThresholdPercent(), resolveDefaultWarnPercent());
        String policy = StrUtil.blankToDefault(active.getExceedPolicy(), resolveDefaultExceedPolicy());

        boolean exceeded = afterUsed > total;
        boolean warned = (afterUsed * 100L) >= ((long) total * warnPercent);

        if (exceeded) {
            int nextExceedCount = ObjectUtil.defaultIfNull(active.getExceedCount(), 0) + 1;
            if (MemberPointBudgetDO.POLICY_BLOCK.equalsIgnoreCase(policy)) {
                // BLOCK 策略：拦截发放，记录超预算次数与最近预警时间，不增加已用额度
                memberPointBudgetMapper.updateById(MemberPointBudgetDO.builder()
                        .id(active.getId())
                        .warnTriggered(true)
                        .exceedCount(nextExceedCount)
                        .lastWarnTime(LocalDateTime.now())
                        .build());
                log.warn("[checkAndConsumeBudget][积分预算超限 BLOCK 拦截] budgetId={} period={} total={} used={} request={} biz={}",
                        active.getId(), active.getPeriodKey(), total, currentUsed, point, bizDesc);
                return false;
            }
            // WARN_AND_RECORD 策略：记录超预算告警与留痕，放行本次发放
            memberPointBudgetMapper.updateById(MemberPointBudgetDO.builder()
                    .id(active.getId())
                    .usedBudget(afterUsed)
                    .warnTriggered(true)
                    .exceedCount(nextExceedCount)
                    .lastWarnTime(LocalDateTime.now())
                    .build());
            log.warn("[checkAndConsumeBudget][积分预算超限 WARN_AND_RECORD 放行] budgetId={} period={} total={} afterUsed={} biz={}",
                    active.getId(), active.getPeriodKey(), total, afterUsed, bizDesc);
            return true;
        }

        MemberPointBudgetDO update = MemberPointBudgetDO.builder()
                .id(active.getId())
                .usedBudget(afterUsed)
                .build();
        if (warned) {
            update.setWarnTriggered(true);
            update.setLastWarnTime(LocalDateTime.now());
            log.warn("[checkAndConsumeBudget][积分预算触发预警] budgetId={} period={} total={} afterUsed={} threshold={}% biz={}",
                    active.getId(), active.getPeriodKey(), total, afterUsed, warnPercent, bizDesc);
        }
        memberPointBudgetMapper.updateById(update);
        return true;
    }

    private MemberPointBudgetDO validateBudgetExists(Long id) {
        MemberPointBudgetDO budget = memberPointBudgetMapper.selectById(id);
        if (budget == null) {
            throw exception(POINT_BUDGET_NOT_EXISTS);
        }
        return budget;
    }

    private int resolveDefaultWarnPercent() {
        Map<String, Object> policy = mallRuleConfigService.getRuleMap(RULE_KEY_BUDGET_POLICY);
        Object val = policy.get("warnThresholdPercent");
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        return 80;
    }

    private String resolveDefaultExceedPolicy() {
        Map<String, Object> policy = mallRuleConfigService.getRuleMap(RULE_KEY_BUDGET_POLICY);
        Object val = policy.get("onExceed");
        if (val != null && StrUtil.isNotBlank(String.valueOf(val))) {
            return String.valueOf(val);
        }
        return MemberPointBudgetDO.POLICY_WARN_AND_RECORD;
    }

}
