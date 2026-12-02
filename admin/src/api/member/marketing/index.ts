import request from '@/config/axios'

export const getPlanPage = async (params: any) => {
  return await request.get({ url: '/member/marketing/plan/page', params })
}

export const createPlan = async (data: any) => {
  return await request.post({ url: '/member/marketing/plan/create', data })
}

export const updatePlan = async (data: any) => {
  return await request.put({ url: '/member/marketing/plan/update', data })
}

export const deletePlan = async (id: number) => {
  return await request.delete({ url: '/member/marketing/plan/delete', params: { id } })
}

export const importPlans = async (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return await request.upload({ url: '/member/marketing/plan/import', data: formData })
}

export const previewAudience = async (data: any) => {
  return await request.post({ url: '/member/marketing/plan/preview', data })
}

export const executePlan = async (planId: number) => {
  return await request.post({ url: '/member/marketing/plan/execute', params: { planId } })
}

export const getRecordPage = async (params: any) => {
  return await request.get({ url: '/member/marketing/record/page', params })
}

export const updateRecord = async (data: any) => {
  return await request.put({ url: '/member/marketing/record/update', data })
}
