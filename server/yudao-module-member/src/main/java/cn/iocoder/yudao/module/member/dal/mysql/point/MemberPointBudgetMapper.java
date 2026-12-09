package cn.iocoder.yudao.module.member.dal.mysql.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointBudgetDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员积分周期预算 Mapper（FR-051）
 */
@Mapper
public interface MemberPointBudgetMapper extends BaseMapperX<MemberPointBudgetDO> {

    default PageResult<MemberPointBudgetDO> selectPage(PageParam pageParam, String periodType,
                                                       String periodKey, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<MemberPointBudgetDO>()
                .eqIfPresent(MemberPointBudgetDO::getPeriodType, periodType)
                .likeIfPresent(MemberPointBudgetDO::getPeriodKey, periodKey)
                .eqIfPresent(MemberPointBudgetDO::getStatus, status)
                .orderByDesc(MemberPointBudgetDO::getId));
    }

    /**
     * 查询当前生效的积分预算（已启用且当前时间落在统计周期内）
     */
    default List<MemberPointBudgetDO> selectActiveBudgets(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<MemberPointBudgetDO>()
                .eq(MemberPointBudgetDO::getStatus, 0)
                .le(MemberPointBudgetDO::getStartTime, now)
                .ge(MemberPointBudgetDO::getEndTime, now)
                .orderByDesc(MemberPointBudgetDO::getId));
    }

}
