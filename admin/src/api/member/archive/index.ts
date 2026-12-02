import request from '@/config/axios'

export interface ArchiveVO {
  id?: number
  nickname?: string
  mobile?: string
  avatar?: string
  createTime?: string
  status?: number
  point?: number
  sourceName?: string
  sourceType?: number
  tags?: { id: number; name: string; sourceType: number }[]
  answers?: { question: string; options: string[] }[]
  followList?: { id: number; content: string; creator: string; createTime: string }[]
}

export const getArchive = async (userId: number) => {
  return await request.get({ url: '/member/archive/get', params: { userId } })
}

export const assignTags = async (userId: number, tagIds: number[]) => {
  return await request.put({ url: '/member/archive/tag/assign', params: { userId }, data: tagIds })
}

export const removeUserTag = async (userId: number, tagId: number) => {
  return await request.delete({ url: '/member/archive/tag/remove', params: { userId, tagId } })
}

export const addFollow = async (data: { userId: number; content: string }) => {
  return await request.post({ url: '/member/archive/follow/create', data })
}

export const getFollowList = async (userId: number) => {
  return await request.get({ url: '/member/archive/follow/list', params: { userId } })
}

export const filterMembers = async (data: any) => {
  return await request.post({ url: '/member/archive/filter-page', data })
}

export const exportMembers = async (params: any) => {
  return await request.download({ url: '/member/archive/export', params })
}
export const getArchiveStatistics = async () => {
  return await request.get({ url: '/member/archive/statistics' })
}
