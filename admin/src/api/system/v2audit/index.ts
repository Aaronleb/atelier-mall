import request from '@/config/axios'

export interface MallV2AuditLogVO {
  id: number
  eventType: string
  userId?: number
  username: string
  roleCodes: string
  requestMethod: string
  requestUrl: string
  targetResource: string
  beforeSummary: string
  afterSummary: string
  resultStatus: string
  reason: string
  clientIp: string
  createTime: string
}

// 分页查询 V2 运营与越权审计日志（只读，不提供删除接口）
export const getV2AuditLogPage = async (params: any) => {
  return await request.get({ url: '/system/v2-audit-log/page', params })
}
