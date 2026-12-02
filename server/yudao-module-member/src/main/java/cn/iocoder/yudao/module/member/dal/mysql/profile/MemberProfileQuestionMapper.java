package cn.iocoder.yudao.module.member.dal.mysql.profile;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileQuestionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberProfileQuestionMapper extends BaseMapperX<MemberProfileQuestionDO> {

    default List<MemberProfileQuestionDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<MemberProfileQuestionDO>()
                .eq(MemberProfileQuestionDO::getStatus, 0)
                .orderByAsc(MemberProfileQuestionDO::getSort));
    }

    default List<MemberProfileQuestionDO> selectListAll() {
        return selectList(new LambdaQueryWrapperX<MemberProfileQuestionDO>()
                .orderByAsc(MemberProfileQuestionDO::getSort));
    }

}
