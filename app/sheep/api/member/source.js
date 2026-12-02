import request from '@/sheep/request';

const SourceApi = {
  // 获得启用的来源列表
  getList: () => {
    return request({ url: '/member/source/list', method: 'GET' });
  },
  // 记录首次来源
  report: (code) => {
    return request({ url: '/member/source/report', method: 'GET', params: { code } });
  },
  // 获得我绑定的来源
  getMine: () => {
    return request({ url: '/member/source/get', method: 'GET' });
  },
};

export default SourceApi;
