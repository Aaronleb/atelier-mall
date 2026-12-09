import request from '@/config/axios'

export interface ProfileOptionVO {
  id?: number
  label?: string
  tagId?: number
  sort?: number
  status?: number
}

export interface ProfileQuestionVO {
  id?: number
  title?: string
  type?: number
  stage?: number
  purpose?: string
  collectEntry?: string
  required?: boolean
  allowThirdPartySync?: boolean
  thirdPartyFieldKey?: string
  fieldVersion?: number
  answerCount?: number
  sort?: number
  status?: number
  options?: ProfileOptionVO[]
}

export const getQuestionList = async () => {
  return await request.get({ url: '/member/profile/question/list' })
}

export const createQuestion = async (data: ProfileQuestionVO) => {
  return await request.post({ url: '/member/profile/question/create', data })
}

export const updateQuestion = async (data: ProfileQuestionVO) => {
  return await request.put({ url: '/member/profile/question/update', data })
}

export const deleteQuestion = async (id: number) => {
  return await request.delete({ url: '/member/profile/question/delete', params: { id } })
}

export const getMemberProfileAnswers = async (userId: number) => {
  return await request.get({ url: '/member/profile/answer/get', params: { userId } })
}

export const updateMemberProfileAnswers = async (userId: number, answers: any[]) => {
  return await request.put({
    url: '/member/profile/answer/update',
    params: { userId },
    data: { answers },
  })
}
