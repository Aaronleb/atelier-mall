package cn.iocoder.yudao.module.member.api.profile;

import cn.iocoder.yudao.module.member.dal.mysql.profile.MemberProfileAnswerMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 动态画像 API 实现类
 */
@Service
public class MemberProfileApiImpl implements MemberProfileApi {

    @Resource
    private MemberProfileAnswerMapper memberProfileAnswerMapper;

    @Override
    public int getAnsweredQuestionCount(Long userId) {
        return memberProfileAnswerMapper.selectListByUserId(userId).size();
    }

}
