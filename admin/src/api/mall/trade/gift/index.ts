import request from '@/config/axios'

export interface TradeGiftPageReqVO {
  pageNo: number
  pageSize: number
  payerUserId?: number
  receiverUserId?: number
  orderId?: number
  orderNo?: string
  giftStatus?: string
  pointGrantStatus?: string
  createTime?: string[]
}

export interface TradeGiftVO {
  id: number
  orderId: number
  orderNo: string
  giftToken: string
  payerUserId: number
  payerNickname?: string
  receiverUserId?: number
  receiverNickname?: string
  giftStatus: string
  giftMessage?: string
  expireTime?: string
  claimTime?: string
  receiverName?: string
  receiverMobile?: string
  receiverDetailAddress?: string
  spuName?: string
  productCount?: number
  payPrice?: number
  payStatus?: boolean
  payTime?: string
  orderStatus?: number
  logisticsNo?: string
  deliveryTime?: string
  refundStatus?: number
  refundPrice?: number
  pointGrantStatus: string
  pointOwner?: string
  pointPayerGranted?: number
  pointReceiverGranted?: number
  version?: number
  remark?: string
  createTime?: string
}

export interface TradeGiftManualActionReqVO {
  orderId: number
  reason: string
}

// 获得礼赠记录分页（支持送礼人/收礼人双维度筛选）
export const getGiftPage = async (params: TradeGiftPageReqVO) => {
  return await request.get<PageResult<TradeGiftVO[]>>({
    url: '/trade/gift/page',
    params
  })
}

// 批量触发超时未领取礼赠处理
export const triggerBatchTimeout = async () => {
  return await request.post<number>({
    url: '/trade/gift/timeout'
  })
}

// 授权手工触发单笔礼赠超时处理（留审计日志）
export const manualTimeoutGift = async (data: TradeGiftManualActionReqVO) => {
  return await request.post<boolean>({
    url: '/trade/gift/manual-timeout',
    data
  })
}

// 授权手工取消单笔礼赠订单（留审计日志）
export const manualCancelGift = async (data: TradeGiftManualActionReqVO) => {
  return await request.post<boolean>({
    url: '/trade/gift/manual-cancel',
    data
  })
}
