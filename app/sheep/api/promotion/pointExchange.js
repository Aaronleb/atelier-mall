import request from '@/sheep/request';

const PointExchangeApi = {
  // 可兑换的券列表
  getList: () => {
    return request({ url: '/promotion/point-exchange/list', method: 'GET', showLoading: true });
  },
  // 积分兑换
  exchange: (ruleId) => {
    return request({ url: '/promotion/point-exchange/exchange', method: 'POST', data: {}, params: { ruleId } });
  },
};

export default PointExchangeApi;
