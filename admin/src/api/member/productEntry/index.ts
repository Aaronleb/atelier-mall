import request from '@/config/axios'

export interface ProductEntryVO {
  id?: number
  name?: string
  channelCode?: string
  spuId?: number
  spuName?: string
  status?: number
  startTime?: string
  endTime?: string
  remark?: string
  changeHistoryJson?: string
  spuOffShelfRisk?: boolean
  spuStatusText?: string
  entryPath?: string
  createTime?: string
}

export const getProductEntryPage = async (params: any) => {
  return await request.get({ url: '/member/product-entry/page', params })
}

export const createProductEntry = async (data: ProductEntryVO) => {
  return await request.post({ url: '/member/product-entry/create', data })
}

export const updateProductEntry = async (data: ProductEntryVO) => {
  return await request.put({ url: '/member/product-entry/update', data })
}

export const updateProductEntryStatus = async (id: number, status: number) => {
  return await request.put({ url: '/member/product-entry/update-status', params: { id, status } })
}

export const deleteProductEntry = async (id: number) => {
  return await request.delete({ url: '/member/product-entry/delete', params: { id } })
}

export const getProductEntryStats = async (params: any) => {
  return await request.get({ url: '/member/product-entry/stats', params })
}

export const exportProductEntryStats = async (params: any) => {
  return await request.download({ url: '/member/product-entry/export', params })
}
