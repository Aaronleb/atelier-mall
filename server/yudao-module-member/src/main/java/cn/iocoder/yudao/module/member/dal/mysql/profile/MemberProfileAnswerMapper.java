package cn.iocoder.yudao.module.member.dal.mysql.profile;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.profile.MemberProfileAnswerDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MemberProfileAnswerMapper extends BaseMapperX<MemberProfileAnswerDO> {

    default List<MemberProfileAnswerDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<MemberProfileAnswerDO>()
                .eq(MemberProfileAnswerDO::getUserId, userId));
    }

    default MemberProfileAnswerDO selectByUserIdAndQuestionId(Long userId, Long questionId) {
        return selectOne(new LambdaQueryWrapperX<MemberProfileAnswerDO>()
                .eq(MemberProfileAnswerDO::getUserId, userId)
                .eq(MemberProfileAnswerDO::getQuestionId, questionId));
    }

    default Long selectCountByQuestionId(Long questionId) {
        return selectCount(new LambdaQueryWrapperX<MemberProfileAnswerDO>()
                .eq(MemberProfileAnswerDO::getQuestionId, questionId));
    }

    default List<MemberProfileAnswerDO> selectListByQuestionId(Long questionId) {
        return selectList(new LambdaQueryWrapperX<MemberProfileAnswerDO>()
                .eq(MemberProfileAnswerDO::getQuestionId, questionId));
    }

}
