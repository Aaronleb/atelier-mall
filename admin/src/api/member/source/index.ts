import request from '@/config/axios'

export interface SourceVO {
  id?: number
  name?: string
  code?: string
  type?: number
  description?: string
  startTime?: Date | string
  endTime?: Date | string
  sort?: number
  status?: number
  createTime?: Date | string
}

export const getSourcePage = async (params: any) => {
  return await request.get({ url: '/member/source/page', params })
}

export const getSourceList = async () => {
  return await request.get({ url: '/member/source/list' })
}

export const createSource = async (data: SourceVO) => {
  return await request.post({ url: '/member/source/create', data })
}

export const updateSource = async (data: SourceVO) => {
  return await request.put({ url: '/member/source/update', data })
}

export const deleteSource = async (id: number) => {
  return await request.delete({ url: '/member/source/delete', params: { id } })
}
