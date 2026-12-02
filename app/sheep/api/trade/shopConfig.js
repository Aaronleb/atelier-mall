import request from '@/sheep/request';

const ShopConfigApi = {
  // 店铺配置（闪屏/品牌故事/热词/客服码）
  getConfig: () => {
    return request({
      url: '/trade/shop-config/get',
      method: 'GET',
    });
  },
};

export default ShopConfigApi;
