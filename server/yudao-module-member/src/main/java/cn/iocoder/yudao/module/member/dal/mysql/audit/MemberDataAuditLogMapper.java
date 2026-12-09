package cn.iocoder.yudao.module.member.dal.mysql.audit;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.audit.MemberDataAuditLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberDataAuditLogMapper extends BaseMapperX<MemberDataAuditLogDO> {

    default List<MemberDataAuditLogDO> selectRecentByAction(String actionType, int limit) {
        return selectList(new LambdaQueryWrapperX<MemberDataAuditLogDO>()
                .eqIfPresent(MemberDataAuditLogDO::getActionType, actionType)
                .orderByDesc(MemberDataAuditLogDO::getId)
                .last("LIMIT " + Math.max(1, Math.min(limit, 200))));
    }

}
