package cn.iocoder.yudao.module.member.service.point;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRewardRuleDO;
import cn.iocoder.yudao.module.member.dal.mysql.point.MemberPointRecordMapper;
import cn.iocoder.yudao.module.member.dal.mysql.point.MemberPointRewardRuleMapper;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.POINT_REWARD_RULE_NOT_EXISTS;

/**
 * 会员积分奖励规则 Service 实现（FR-040）
 */
@Slf4j
@Service
@Validated
public class MemberPointRewardRuleServiceImpl implements MemberPointRewardRuleService {

    @Resource
    private MemberPointRewardRuleMapper memberPointRewardRuleMapper;

    @Resource
    private MemberPointRecordMapper memberPointRecordMapper;

    @Resource
    private MemberPointRecordService memberPointRecordService;

    @Override
    public Long createRewardRule(MemberPointRewardRuleDO rule) {
        if (rule.getPerUserLimit() == null) {
            rule.setPerUserLimit(1);
        }
        if (rule.getStackable() == null) {
            rule.setStackable(false);
        }
        if (rule.getStatus() == null) {
            rule.setStatus(0);
        }
        rule.setVersion(1);
        memberPointRewardRuleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    public void updateRewardRule(MemberPointRewardRuleDO rule) {
        MemberPointRewardRuleDO existing = validateRuleExists(rule.getId());
        int nextVersion = ObjectUtil.defaultIfNull(existing.getVersion(), 1) + 1;
        MemberPointRewardRuleDO update = MemberPointRewardRuleDO.builder()
                .id(existing.getId())
                .sceneCode(StrUtil.blankToDefault(rule.getSceneCode(), existing.getSceneCode()))
                .sceneName(StrUtil.blankToDefault(rule.getSceneName(), existing.getSceneName()))
                .rewardPoint(ObjectUtil.defaultIfNull(rule.getRewardPoint(), existing.getRewardPoint()))
                .perUserLimit(ObjectUtil.defaultIfNull(rule.getPerUserLimit(), existing.getPerUserLimit()))
                .stackable(ObjectUtil.defaultIfNull(rule.getStackable(), existing.getStackable()))
                .effectiveStartTime(rule.getEffectiveStartTime() != null ? rule.getEffectiveStartTime() : existing.getEffectiveStartTime())
                .effectiveEndTime(rule.getEffectiveEndTime() != null ? rule.getEffectiveEndTime() : existing.getEffectiveEndTime())
                .status(ObjectUtil.defaultIfNull(rule.getStatus(), existing.getStatus()))
                .version(nextVersion)
                .changeAuditRemark(StrUtil.blankToDefault(rule.getChangeAuditRemark(), "管理员更新积分奖励规则 v" + nextVersion))
                .build();
        memberPointRewardRuleMapper.updateById(update);
    }

    @Override
    public void updateRewardRuleStatus(Long id, Integer status, String changeAuditRemark) {
        MemberPointRewardRuleDO existing = validateRuleExists(id);
        int nextVersion = ObjectUtil.defaultIfNull(existing.getVersion(), 1) + 1;
        MemberPointRewardRuleDO update = MemberPointRewardRuleDO.builder()
                .id(id)
                .status(status)
                .version(nextVersion)
                .changeAuditRemark(StrUtil.blankToDefault(changeAuditRemark,
                        Integer.valueOf(0).equals(status) ? "启用奖励规则" : "停用奖励规则"))
                .build();
        memberPointRewardRuleMapper.updateById(update);
    }

    @Override
    public void deleteRewardRule(Long id) {
        validateRuleExists(id);
        memberPointRewardRuleMapper.deleteById(id);
    }

    @Override
    public MemberPointRewardRuleDO getRewardRule(Long id) {
        return memberPointRewardRuleMapper.selectById(id);
    }

    @Override
    public MemberPointRewardRuleDO getRewardRuleBySceneCode(String sceneCode) {
        if (StrUtil.isBlank(sceneCode)) {
            return null;
        }
        return memberPointRewardRuleMapper.selectBySceneCode(sceneCode);
    }

    @Override
    public PageResult<MemberPointRewardRuleDO> getRewardRulePage(PageParam pageParam, String sceneCode,
                                                                 String sceneName, Integer status) {
        return memberPointRewardRuleMapper.selectPage(pageParam, sceneCode, sceneName, status);
    }

    @Override
    public List<MemberPointRewardRuleDO> getEnabledRewardRuleList() {
        return memberPointRewardRuleMapper.selectEnabledList();
    }

    @Override
    public boolean grantRewardByScene(Long userId, String sceneCode, String bizId) {
        MemberPointRewardRuleDO rule = getRewardRuleBySceneCode(sceneCode);
        if (rule == null || !Integer.valueOf(0).equals(rule.getStatus())) {
            log.info("[grantRewardByScene][规则不存在或已停用] userId={} sceneCode={} bizId={}", userId, sceneCode, bizId);
            return false;
        }
        if (rule.getRewardPoint() == null || rule.getRewardPoint() <= 0) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (rule.getEffectiveStartTime() != null && now.isBefore(rule.getEffectiveStartTime())) {
            log.info("[grantRewardByScene][规则未到生效时间] sceneCode={} start={}", sceneCode, rule.getEffectiveStartTime());
            return false;
        }
        if (rule.getEffectiveEndTime() != null && now.isAfter(rule.getEffectiveEndTime())) {
            log.info("[grantRewardByScene][规则已过生效时间] sceneCode={} end={}", sceneCode, rule.getEffectiveEndTime());
            return false;
        }

        // 每人限次校验（0 表示不限）
        String sceneBizPrefix = sceneCode + ":";
        if (rule.getPerUserLimit() != null && rule.getPerUserLimit() > 0) {
            Long grantedCount = memberPointRecordMapper.selectCountByUserIdAndBizTypeAndPrefix(
                    userId, MemberPointBizTypeEnum.TASK_REWARD.getType(), sceneBizPrefix);
            if (grantedCount != null && grantedCount >= rule.getPerUserLimit()) {
                log.info("[grantRewardByScene][已达每人限次] userId={} sceneCode={} limit={} granted={}",
                        userId, sceneCode, rule.getPerUserLimit(), grantedCount);
                return false;
            }
        }

        String composedBizId = sceneBizPrefix + bizId;
        String desc = StrUtil.format("{}（规则v{}）获得 {} 积分", rule.getSceneName(), rule.getVersion(), rule.getRewardPoint());
        return memberPointRecordService.createPointRecordIdempotent(
                userId, rule.getRewardPoint(), MemberPointBizTypeEnum.TASK_REWARD, composedBizId, desc);
    }

    private MemberPointRewardRuleDO validateRuleExists(Long id) {
        MemberPointRewardRuleDO rule = memberPointRewardRuleMapper.selectById(id);
        if (rule == null) {
            throw exception(POINT_REWARD_RULE_NOT_EXISTS);
        }
        return rule;
    }

}
