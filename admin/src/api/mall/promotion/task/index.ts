import request from '@/config/axios'

export interface TaskConfigVO {
  id?: number
  type?: number
  name?: string
  description?: string
  weight?: number
  status?: number
  conditionValue?: number
  rewardCouponTemplateIds?: string
  rewardPoint?: number
}

export const getTaskPage = async (params: any) => {
  return await request.get({ url: '/trade/task/page', params })
}

export const getTaskList = async () => {
  return await request.get({ url: '/trade/task/list' })
}

export const createTask = async (data: any) => {
  return await request.post({ url: '/trade/task/create', data })
}

export const updateTask = async (data: any) => {
  return await request.put({ url: '/trade/task/update', data })
}

export const deleteTask = async (id: number) => {
  return await request.delete({ url: '/trade/task/delete', params: { id } })
}

export const getTaskRecordPage = async (params: any) => {
  return await request.get({ url: '/trade/task/record/page', params })
}
