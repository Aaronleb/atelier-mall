package cn.iocoder.yudao.module.member.dal.mysql.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointManualAdjustLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员积分人工调整审计日志 Mapper（FR-051）
 */
@Mapper
public interface MemberPointManualAdjustLogMapper extends BaseMapperX<MemberPointManualAdjustLogDO> {

    default PageResult<MemberPointManualAdjustLogDO> selectPage(PageParam pageParam, Long userId,
                                                                Long operatorId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<MemberPointManualAdjustLogDO>()
                .eqIfPresent(MemberPointManualAdjustLogDO::getUserId, userId)
                .eqIfPresent(MemberPointManualAdjustLogDO::getOperatorId, operatorId)
                .orderByDesc(MemberPointManualAdjustLogDO::getId));
    }

}
