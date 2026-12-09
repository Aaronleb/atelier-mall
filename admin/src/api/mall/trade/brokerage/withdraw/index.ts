import request from '@/config/axios'

export interface BrokerageWithdrawVO {
  id: number
  userId: number
  price: number
  feePrice: number
  totalPrice: number
  type: number
  userName: string
  userAccount: string
  bankName: string
  bankAddress: string
  qrCodeUrl: string
  status: number
  auditReason: string
  auditTime: Date
  remark: string
  payTransferId?: number
  transferChannelCode?: string
  transferTime?: Date
  transferErrorMsg?: string
}

// 查询佣金提现列表
export const getBrokerageWithdrawPage = async (params: any) => {
  return await request.get({ url: `/trade/brokerage-withdraw/page`, params })
}

// 查询佣金提现详情
export const getBrokerageWithdraw = async (id: number) => {
  return await request.get({ url: `/trade/brokerage-withdraw/get?id=` + id })
}

// 佣金提现 - 通过申请
export const approveBrokerageWithdraw = async (id: number) => {
  return await request.put({ url: `/trade/brokerage-withdraw/approve?id=` + id })
}

// 审核佣金提现 - 驳回申请
export const rejectBrokerageWithdraw = async (data: BrokerageWithdrawVO) => {
  return await request.put({ url: `/trade/brokerage-withdraw/reject`, data })
}

// 财务结算 - 确认打款成功（与审核权限分离，必须提供真实打款回执单号）
export const settleWithdrawSuccess = async (data: {
  id: number
  settleBatchNo?: string
  settleReceiptNo: string
}) => {
  return await request.put({ url: `/trade/brokerage-withdraw/settle-success`, data })
}

// 财务结算 - 记录结算失败并按规则恢复余额
export const settleWithdrawFail = async (data: {
  id: number
  settleBatchNo?: string
  failReason: string
  restoreBalance?: boolean
}) => {
  return await request.put({ url: `/trade/brokerage-withdraw/settle-fail`, data })
}

// 财务对账 - 导出提现结算记录
export const exportBrokerageWithdraw = async (params: any) => {
  return await request.download({ url: `/trade/brokerage-withdraw/export-excel`, params })
}
