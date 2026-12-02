package cn.iocoder.yudao.module.member.service.profile;

import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionRespVO;
import cn.iocoder.yudao.module.member.controller.admin.profile.vo.MemberProfileQuestionSaveReqVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileQuestionnaireRespVO;
import cn.iocoder.yudao.module.member.controller.app.profile.vo.AppMemberProfileSubmitReqVO;

import java.util.List;
import java.util.Map;

/**
 * 动态画像 Service 接口（PRD B02）
 */
public interface MemberProfileService {

    /**
     * 获得问卷（含我的答案）
     */
    AppMemberProfileQuestionnaireRespVO getQuestionnaire(Long userId);

    /**
     * 提交/修改画像答案，并同步标签
     */
    void submitAnswers(Long userId, AppMemberProfileSubmitReqVO reqVO);

    /**
     * 获得用户答案 Map：questionId -> optionIds
     */
    Map<Long, List<Long>> getAnswerMap(Long userId);

    // ========== 管理后台 ==========

    List<MemberProfileQuestionRespVO> getQuestionList();

    Long createQuestion(MemberProfileQuestionSaveReqVO reqVO);

    void updateQuestion(MemberProfileQuestionSaveReqVO reqVO);

    void deleteQuestion(Long id);

}
