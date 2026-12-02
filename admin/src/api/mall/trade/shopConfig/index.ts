import request from '@/config/axios'

export interface ShopConfigVO {
  splashEnabled?: boolean
  splashImage?: string
  splashStory?: string
  brandStory?: string
  searchHotWords?: string
  kefuQrcode?: string
  kefuWecom?: string
}

export const getShopConfig = async () => {
  return await request.get({ url: '/trade/shop-config/get' })
}

export const saveShopConfig = async (data: ShopConfigVO) => {
  return await request.put({ url: '/trade/shop-config/save', data })
}
