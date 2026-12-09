import request from '@/config/axios'

export interface RuleConfigVO {
  id?: number
  ruleKey: string
  oqCode?: string
  moduleName?: string
  ruleName?: string
  ruleValueJson?: string
  frozen?: boolean
  publicVisible?: boolean
  version?: number
  remark?: string
  createTime?: string
  updateTime?: string
}

export const getRuleConfigList = (params?: { moduleName?: string }) => {
  return request.get({ url: '/member/rule-config/list', params })
}

export const saveRuleConfig = (data: RuleConfigVO) => {
  return request.post({ url: '/member/rule-config/save', data })
}

export const updateRuleConfigFrozen = (params: {
  ruleKey: string
  frozen: boolean
  remark?: string
}) => {
  return request.put({ url: '/member/rule-config/freeze', params })
}
