package cn.iocoder.yudao.module.member.service.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointBudgetDO;

/**
 * 会员积分周期预算 Service（FR-051）
 */
public interface MemberPointBudgetService {

    Long createBudget(MemberPointBudgetDO budget);

    void updateBudget(MemberPointBudgetDO budget);

    void updateBudgetStatus(Long id, Integer status, String remark);

    void deleteBudget(Long id);

    MemberPointBudgetDO getBudget(Long id);

    PageResult<MemberPointBudgetDO> getBudgetPage(PageParam pageParam, String periodType,
                                                  String periodKey, Integer status);

    /**
     * 获取当前生效的预算配置
     */
    MemberPointBudgetDO getActiveBudget();

    /**
     * 校验并消耗周期预算（供积分奖励发放调用）
     *
     * @param point   本次待发放积分（正数）
     * @param bizDesc 业务说明（用于告警日志）
     * @return true 允许发放；false 已被超预算策略 BLOCK 拦截
     */
    boolean checkAndConsumeBudget(Integer point, String bizDesc);

}
