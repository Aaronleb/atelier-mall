import request from '@/config/axios'

export interface ThirdPartySyncLogVO {
  id: number
  userId: number
  maskedUserKey: string
  bizEvent: string
  fieldVersion: number
  payloadSummary: string
  syncStatus: string
  retryable: boolean
  retryCount: number
  errorCode?: string
  errorMsg?: string
  externalId?: string
  idempotentKey?: string
  lastSyncTime?: string
  createTime?: string
}

export const getThirdPartySyncPage = async (params: any) => {
  return await request.get({ url: '/member/third-party-sync/page', params })
}

export const retryThirdPartySync = async (id: number) => {
  return await request.post({ url: '/member/third-party-sync/retry', params: { id } })
}

export const manualResyncUser = async (userId: number) => {
  return await request.post({ url: '/member/third-party-sync/resync-user', params: { userId } })
}
