package cn.iocoder.yudao.module.member.dal.mysql.point;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.point.MemberPointDeficitLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 退款扣回积分不足差额日志 Mapper（FR-052）
 */
@Mapper
public interface MemberPointDeficitLogMapper extends BaseMapperX<MemberPointDeficitLogDO> {

    default MemberPointDeficitLogDO selectByIdempotentKey(String idempotentKey) {
        return selectOne(MemberPointDeficitLogDO::getIdempotentKey, idempotentKey);
    }

    default PageResult<MemberPointDeficitLogDO> selectPage(PageParam pageParam, Long userId,
                                                           Long orderId, Integer status) {
        return selectPage(pageParam, new LambdaQueryWrapperX<MemberPointDeficitLogDO>()
                .eqIfPresent(MemberPointDeficitLogDO::getUserId, userId)
                .eqIfPresent(MemberPointDeficitLogDO::getOrderId, orderId)
                .eqIfPresent(MemberPointDeficitLogDO::getStatus, status)
                .orderByDesc(MemberPointDeficitLogDO::getId));
    }

    default List<MemberPointDeficitLogDO> selectPendingList(Long userId) {
        return selectList(new LambdaQueryWrapperX<MemberPointDeficitLogDO>()
                .eqIfPresent(MemberPointDeficitLogDO::getUserId, userId)
                .eq(MemberPointDeficitLogDO::getStatus, MemberPointDeficitLogDO.STATUS_PENDING));
    }

}
