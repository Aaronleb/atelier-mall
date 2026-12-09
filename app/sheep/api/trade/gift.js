import request from '@/sheep/request';

const GiftApi = {
  // 获得礼赠信息（收礼人免登录，隐私隔离）
  getGiftInfo: (token) => {
    return request({
      url: '/trade/gift/get',
      method: 'GET',
      params: { token },
      showLoading: true,
    });
  },
  // 领取礼赠并填写收货地址（原子防并发）
  claimGift: (data) => {
    return request({
      url: '/trade/gift/claim',
      method: 'POST',
      data,
    });
  },
  // 获得礼赠分享信息（送礼人）
  getGiftShareInfo: (orderId) => {
    return request({
      url: '/trade/gift/share',
      method: 'GET',
      params: { orderId },
    });
  },
  // 礼赠双方视角状态详情（送礼人 / 收礼人隔离，第三人越权拦截）
  getGiftDetailByRole: ({ orderId, token } = {}) => {
    const params = {};
    if (orderId) params.orderId = orderId;
    if (token) params.token = token;
    return request({
      url: '/trade/gift/detail-by-role',
      method: 'GET',
      params,
    });
  },
};

export default GiftApi;
