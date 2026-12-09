import request from '@/config/axios'

export interface DiyPageVO {
  id?: number
  templateId?: number
  name: string
  remark: string
  previewPicUrls: string[]
  property: string
  draftProperty?: string
  publishedVersion?: number
  lastPublishTime?: string
  lastPublisher?: string
  hasUnpublishedDraft?: boolean
}

export interface DiyPagePublishReqVO {
  id: number
  remark?: string
  simulateFail?: boolean
}

export interface DiyPublishLogVO {
  id: number
  pageId: number
  pageName: string
  templateId?: number
  actionType: 'DRAFT_SAVE' | 'PUBLISH'
  operatorId?: number
  operatorName: string
  beforeSummary: string
  afterSummary: string
  targetCheckPassed: boolean
  targetCheckDetail: string
  publishStatus: 'SUCCESS' | 'FAILED'
  failReason: string
  publishedVersion: number
  createTime: string
}

// 查询装修页面列表
export const getDiyPagePage = async (params: any) => {
  return await request.get({ url: `/promotion/diy-page/page`, params })
}

// 查询装修页面详情
export const getDiyPage = async (id: number) => {
  return await request.get({ url: `/promotion/diy-page/get?id=` + id })
}

// 新增装修页面
export const createDiyPage = async (data: DiyPageVO) => {
  return await request.post({ url: `/promotion/diy-page/create`, data })
}

// 修改装修页面
export const updateDiyPage = async (data: DiyPageVO) => {
  return await request.put({ url: `/promotion/diy-page/update`, data })
}

// 删除装修页面
export const deleteDiyPage = async (id: number) => {
  return await request.delete({ url: `/promotion/diy-page/delete?id=` + id })
}

// 获得装修页面属性
export const getDiyPageProperty = async (id: number) => {
  return await request.get({ url: `/promotion/diy-page/get-property?id=` + id })
}

// 更新装修页面属性（保存草稿）
export const updateDiyPageProperty = async (data: DiyPageVO) => {
  return await request.put({ url: `/promotion/diy-page/update-property`, data })
}

// 发布装修页面草稿至线上（需要 promotion:diy-page:publish 独立权限）
export const publishDiyPage = async (data: DiyPagePublishReqVO) => {
  return await request.post({ url: `/promotion/diy-page/publish`, data })
}

// 分页查询装修页面草稿/发布审计日志
export const getDiyPublishLogPage = async (params: any) => {
  return await request.get({ url: `/promotion/diy-page/publish-log/page`, params })
}
