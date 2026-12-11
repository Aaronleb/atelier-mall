import request from '@/config/axios'

export interface TradeReferralVO {
  id: number
  referrerUserId: number
  referrerNickname?: string
  inviteeUserId: number
  inviteeNickname?: string
  entryCode: string
  status: string
  statusName?: string
  firstOrderId?: number
  firstOrderPayPrice?: number
  rewardPoint: number
  rewardTime?: string
  revokeTime?: string
  ruleVersion: number
  remark?: string
  createTime?: string
}

export const getReferralPage = async (params: any) => {
  return await request.get({ url: '/trade/referral/page', params })
}

export const getReferralDetail = async (id: number) => {
  return await request.get({ url: '/trade/referral/get', params: { id } })
}

export const exportReferralExcel = async (params: any) => {
  return await request.download({ url: '/trade/referral/export-excel', params })
}

export const rebindReferral = async (data: {
  id: number
  newReferrerUserId: number
  reason: string
}) => {
  return await request.put({ url: '/trade/referral/rebind', data })
}

export const getReferralAuditPage = async (params: any) => {
  return await request.get({ url: '/trade/referral/audit-page', params })
}
