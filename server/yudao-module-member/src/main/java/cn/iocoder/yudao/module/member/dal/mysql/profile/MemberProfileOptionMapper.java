package cn.iocoder.yudao.module.member.dal.mysql.profile;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileOptionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface MemberProfileOptionMapper extends BaseMapperX<MemberProfileOptionDO> {

    default List<MemberProfileOptionDO> selectListByQuestionIds(Collection<Long> questionIds) {
        return selectList(new LambdaQueryWrapperX<MemberProfileOptionDO>()
                .inIfPresent(MemberProfileOptionDO::getQuestionId, questionIds)
                .orderByAsc(MemberProfileOptionDO::getSort));
    }

    default List<MemberProfileOptionDO> selectListByQuestionId(Long questionId) {
        return selectList(new LambdaQueryWrapperX<MemberProfileOptionDO>()
                .eq(MemberProfileOptionDO::getQuestionId, questionId)
                .orderByAsc(MemberProfileOptionDO::getSort));
    }

}
