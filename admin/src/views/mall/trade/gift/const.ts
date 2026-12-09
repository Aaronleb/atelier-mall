export const GIFT_STATUS = {
  UNPAID: 'UNPAID',
  UNCLAIMED: 'UNCLAIMED',
  CLAIMED: 'CLAIMED',
  EXPIRED: 'EXPIRED',
  CANCELED: 'CANCELED',
  REFUNDED: 'REFUNDED'
} as const

export type GiftStatusCode = (typeof GIFT_STATUS)[keyof typeof GIFT_STATUS]

export const GIFT_STATUS_OPTIONS: Array<{
  value: GiftStatusCode
  label: string
  tagType: 'info' | 'warning' | 'success' | 'danger'
}> = [
  { value: GIFT_STATUS.UNPAID, label: '待支付', tagType: 'info' },
  { value: GIFT_STATUS.UNCLAIMED, label: '待领取', tagType: 'warning' },
  { value: GIFT_STATUS.CLAIMED, label: '已领取', tagType: 'success' },
  { value: GIFT_STATUS.EXPIRED, label: '已超时', tagType: 'danger' },
  { value: GIFT_STATUS.CANCELED, label: '已取消', tagType: 'info' },
  { value: GIFT_STATUS.REFUNDED, label: '已退款', tagType: 'danger' }
]

export const POINT_GRANT_STATUS = {
  NONE: 'NONE',
  PENDING_CONFIRM: 'PENDING_CONFIRM',
  GRANTED: 'GRANTED',
  REVERSED: 'REVERSED'
} as const

export type PointGrantStatusCode = (typeof POINT_GRANT_STATUS)[keyof typeof POINT_GRANT_STATUS]

export const POINT_GRANT_STATUS_OPTIONS: Array<{
  value: PointGrantStatusCode
  label: string
  tagType: 'info' | 'warning' | 'success' | 'danger'
}> = [
  { value: POINT_GRANT_STATUS.NONE, label: '无需发放', tagType: 'info' },
  { value: POINT_GRANT_STATUS.PENDING_CONFIRM, label: '待规则确认', tagType: 'warning' },
  { value: POINT_GRANT_STATUS.GRANTED, label: '已发放', tagType: 'success' },
  { value: POINT_GRANT_STATUS.REVERSED, label: '已冲正扣回', tagType: 'danger' }
]

export const GIFT_PERMISSION = {
  UPDATE: ['trade:gift:update', 'trade:order:update']
}

export const ORDER_REFUND_STATUS_MAP: Record<number, string> = {
  0: '未退款',
  10: '部分退款',
  20: '全部退款'
}
