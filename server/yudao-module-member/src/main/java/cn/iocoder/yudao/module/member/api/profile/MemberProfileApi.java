package cn.iocoder.yudao.module.member.api.profile;

/**
 * 动态画像 API 接口
 */
public interface MemberProfileApi {

    /**
     * 获得会员已完成的画像题目数
     *
     * @param userId 会员编号
     * @return 已完成题数
     */
    int getAnsweredQuestionCount(Long userId);

}
