import request from '@/sheep/request';

const ProfileApi = {
  // 获得画像问卷（含我的答案）
  getQuestionnaire: () => {
    return request({ url: '/member/profile/questionnaire', method: 'GET', showLoading: true });
  },
  // 提交画像答案
  submitAnswers: (answers) => {
    return request({ url: '/member/profile/submit', method: 'POST', data: { answers } });
  },
  // 获得我的答案
  getAnswers: () => {
    return request({ url: '/member/profile/answers', method: 'GET' });
  },
};

export default ProfileApi;
