import request from '@/config/axios'

export interface CaptainApplyVO {
  id: number
  userId: number
  userNickname?: string
  userMobile?: string
  applyStatus: string
  statusName?: string
  realName: string
  contactInfo: string
  applyReason?: string
  agreementVersion?: string
  auditReason?: string
  auditor?: string
  auditTime?: string
  version: number
  createTime?: string
}

export const getCaptainApplyPage = async (params: any) => {
  return await request.get({ url: '/trade/captain/apply/page', params })
}

export const auditCaptainApply = async (data: {
  id: number
  targetStatus: 'APPROVED' | 'REJECTED' | 'DISABLED'
  auditReason?: string
  version?: number
}) => {
  return await request.put({ url: '/trade/captain/apply/audit', data })
}

export const getCaptainApplyLogs = async (applyId: number) => {
  return await request.get({ url: '/trade/captain/apply/logs', params: { applyId } })
}
