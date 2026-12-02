import request from '@/config/axios'

export const getWecomConfig = async () => {
  return await request.get({ url: '/member/wecom/config/get' })
}
export const saveWecomConfig = async (data: any) => {
  return await request.put({ url: '/member/wecom/config/save', data })
}
export const getContactPage = async (params: any) => {
  return await request.get({ url: '/member/wecom/contact/page', params })
}
export const bindContact = async (data: any) => {
  return await request.post({ url: '/member/wecom/contact/bind', data })
}
export const unbindContact = async (userId: number) => {
  return await request.delete({ url: '/member/wecom/contact/unbind', params: { userId } })
}
export const syncTags = async (data: any) => {
  return await request.post({ url: '/member/wecom/sync-tag', data })
}
export const getSyncLogPage = async (params: any) => {
  return await request.get({ url: '/member/wecom/log/page', params })
}
