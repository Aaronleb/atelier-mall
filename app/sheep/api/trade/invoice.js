import request from '@/sheep/request';

const InvoiceApi = {
  // 申请开票
  createInvoice: (data) => {
    return request({
      url: '/trade/invoice/create',
      method: 'POST',
      data,
    });
  },
  // 我的发票列表
  getInvoiceList: () => {
    return request({
      url: '/trade/invoice/list',
      method: 'GET',
      showLoading: true,
    });
  },
  // 发票详情
  getInvoice: (id) => {
    return request({
      url: '/trade/invoice/get',
      method: 'GET',
      params: { id },
    });
  },
};

export default InvoiceApi;
