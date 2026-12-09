import request from '@/config/axios'

export interface CartVO {
  id: number
  userId: number
  userNickname?: string
  spuId: number
  spuName?: string
  skuId: number
  skuProperties?: string[]
  count: number
  selected?: boolean
  createTime?: string
}

export const getCartPage = async (params: any) => {
  return await request.get({ url: '/trade/cart/page', params })
}
