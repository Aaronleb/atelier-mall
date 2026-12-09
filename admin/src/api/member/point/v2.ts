import request from '@/config/axios'

export interface PointBudgetVO {
  id?: number
  budgetName: string
  periodType: 'MONTHLY' | 'QUARTERLY' | 'YEARLY' | 'CUSTOM'
  periodKey: string
  startTime: string
  endTime: string
  totalBudget: number
  usedBudget?: number
  warnThresholdPercent: number
  exceedPolicy: 'WARN_AND_RECORD' | 'BLOCK'
  status: number
  warnTriggered?: boolean
  exceedCount?: number
  lastWarnTime?: string
  remark?: string
}

export interface PointRewardRuleVO {
  id?: number
  sceneCode: string
  sceneName: string
  rewardPoint: number
  perUserLimit: number
  stackable: boolean
  effectiveStartTime?: string
  effectiveEndTime?: string
  status: number
  version?: number
  changeAuditRemark?: string
}

export interface PointManualAdjustReqVO {
  userId: number
  adjustPoint: number
  reason: string
  voucherDesc?: string
}

export interface PointManualAdjustLogVO {
  id: number
  userId: number
  adjustPoint: number
  beforePoint: number
  afterPoint: number
  reason: string
  voucherDesc: string
  operatorId: number
  operatorName: string
  pointRecordId: number
  status: number
  createTime: string
}

export interface PointReconcileDiffItem {
  userId: number
  nickname: string
  userPoint: number
  recordSumPoint: number
  diffPoint: number
}

export interface PointReconcileRespVO {
  checkedUserCount: number
  diffUserCount: number
  balanced: boolean
  totalUserPoint: number
  totalRecordPoint: number
  diffList: PointReconcileDiffItem[]
  pendingDeficitCount: number
  pendingDeficitTotalPoint: number
  reconcileTime: string
}

// ========== 周期预算 ==========
export const getBudgetPage = (params: Record<string, any>) =>
  request.get({ url: '/member/point/budget/page', params })

export const createBudget = (data: PointBudgetVO) =>
  request.post({ url: '/member/point/budget/create', data })

export const updateBudget = (data: PointBudgetVO) =>
  request.put({ url: '/member/point/budget/update', data })

export const updateBudgetStatus = (id: number, status: number, remark?: string) =>
  request.put({ url: '/member/point/budget/update-status', params: { id, status, remark } })

export const deleteBudget = (id: number) =>
  request.delete({ url: '/member/point/budget/delete', params: { id } })

// ========== 奖励规则 ==========
export const getRewardRulePage = (params: Record<string, any>) =>
  request.get({ url: '/member/point/reward-rule/page', params })

export const createRewardRule = (data: PointRewardRuleVO) =>
  request.post({ url: '/member/point/reward-rule/create', data })

export const updateRewardRule = (data: PointRewardRuleVO) =>
  request.put({ url: '/member/point/reward-rule/update', data })

export const updateRewardRuleStatus = (id: number, status: number, changeAuditRemark?: string) =>
  request.put({
    url: '/member/point/reward-rule/update-status',
    params: { id, status, changeAuditRemark }
  })

export const deleteRewardRule = (id: number) =>
  request.delete({ url: '/member/point/reward-rule/delete', params: { id } })

// ========== 人工调整与对账 ==========
export const manualAdjustPoint = (data: PointManualAdjustReqVO) =>
  request.post({ url: '/member/point/manual-adjust', data })

export const getManualAdjustLogPage = (params: Record<string, any>) =>
  request.get({ url: '/member/point/manual-adjust/page', params })

export const reconcilePoints = (userId?: number) =>
  request.get<PointReconcileRespVO>({
    url: '/member/point/reconcile',
    params: userId ? { userId } : {}
  })

export const getDeficitLogPage = (params: Record<string, any>) =>
  request.get({ url: '/member/point/deficit/page', params })
