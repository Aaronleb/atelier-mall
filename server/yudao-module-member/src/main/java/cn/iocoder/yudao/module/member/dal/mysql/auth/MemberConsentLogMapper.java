package cn.iocoder.yudao.module.member.dal.mysql.auth;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.auth.MemberConsentLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberConsentLogMapper extends BaseMapperX<MemberConsentLogDO> {

    default MemberConsentLogDO selectLatestByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<MemberConsentLogDO>()
                .eq(MemberConsentLogDO::getUserId, userId)
                .orderByDesc(MemberConsentLogDO::getConsentTime)
                .orderByDesc(MemberConsentLogDO::getId)
                .last("LIMIT 1"));
    }

    default List<MemberConsentLogDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<MemberConsentLogDO>()
                .eq(MemberConsentLogDO::getUserId, userId)
                .orderByDesc(MemberConsentLogDO::getConsentTime)
                .orderByDesc(MemberConsentLogDO::getId));
    }

}
