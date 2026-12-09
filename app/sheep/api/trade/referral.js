import request from '@/sheep/request';

const ReferralApi = {
  // 获取我的个人推荐入口与单层积分规则（不含现金佣金/团队字段）
  getMyEntry: () => {
    return request({
      url: '/trade/referral/my-entry',
      method: 'GET',
    });
  },
  // 获取我的单层推荐记录分页
  getReferralPage: (params) => {
    return request({
      url: '/trade/referral/page',
      method: 'GET',
      params,
    });
  },
  // 建立单层推荐关系
  bindReferral: (data) => {
    return request({
      url: '/trade/referral/bind',
      method: 'POST',
      data,
      custom: {
        showError: false,
        showLoading: false,
        showSuccess: false,
      },
    });
  },
};

export default ReferralApi;
