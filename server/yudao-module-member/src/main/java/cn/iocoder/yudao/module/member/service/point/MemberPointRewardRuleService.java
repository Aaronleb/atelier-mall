package cn.iocoder.yudao.module.member.service.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointRewardRuleDO;

import java.util.List;

/**
 * 会员积分奖励规则 Service（FR-040）
 */
public interface MemberPointRewardRuleService {

    Long createRewardRule(MemberPointRewardRuleDO rule);

    void updateRewardRule(MemberPointRewardRuleDO rule);

    void updateRewardRuleStatus(Long id, Integer status, String changeAuditRemark);

    void deleteRewardRule(Long id);

    MemberPointRewardRuleDO getRewardRule(Long id);

    MemberPointRewardRuleDO getRewardRuleBySceneCode(String sceneCode);

    PageResult<MemberPointRewardRuleDO> getRewardRulePage(PageParam pageParam, String sceneCode,
                                                          String sceneName, Integer status);

    List<MemberPointRewardRuleDO> getEnabledRewardRuleList();

    /**
     * 按场景规则幂等发放行为奖励积分
     *
     * @param userId    会员编号
     * @param sceneCode 场景代码
     * @param bizId     业务事件唯一编号
     * @return true 表示本次实际发放成功；false 表示规则未生效/超限次/重复事件幂等拦截/预算拦截
     */
    boolean grantRewardByScene(Long userId, String sceneCode, String bizId);

}
