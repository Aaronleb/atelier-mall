import request from '@/config/axios'

export interface InvoiceVO {
  id?: number
  userId?: number
  orderId?: number
  type?: number
  title?: string
  taxNo?: string
  content?: string
  amount?: number
  email?: string
  mobile?: string
  status?: number
  fileUrl?: string
  remark?: string
  auditTime?: Date
  createTime?: Date
}

export const getInvoicePage = async (params: any) => {
  return await request.get({ url: '/trade/invoice/page', params })
}

export const issueInvoice = async (data: { id: number; fileUrl?: string; remark?: string }) => {
  return await request.put({ url: '/trade/invoice/issue', data })
}

export const rejectInvoice = async (data: { id: number; remark: string }) => {
  return await request.put({ url: '/trade/invoice/reject', data })
}
