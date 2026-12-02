import request from '@/sheep/request';

const GiftApi = {
  // 获得礼赠信息（收礼人免登录）
  getGiftInfo: (token) => {
    return request({
      url: '/trade/gift/get',
      method: 'GET',
      params: { token },
      showLoading: true,
    });
  },
  // 领取礼赠并填写收货地址
  claimGift: (data) => {
    return request({
      url: '/trade/gift/claim',
      method: 'POST',
      data,
    });
  },
  // 获得礼赠分享信息（下单人）
  getGiftShareInfo: (orderId) => {
    return request({
      url: '/trade/gift/share',
      method: 'GET',
      params: { orderId },
    });
  },
};

export default GiftApi;
