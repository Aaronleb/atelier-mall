import request from '@/sheep/request';

const ProductEntryApi = {
  // 解析商品专属链接/二维码：有效时返回目标商品详情路径，并记录访问
  resolve: (code, visitorId) => {
    return request({
      url: '/member/product-entry/resolve',
      method: 'GET',
      params: { code, visitorId },
      custom: {
        auth: false,
        showLoading: false,
        showError: false,
        showSuccess: false,
      },
    });
  },
};

export default ProductEntryApi;
