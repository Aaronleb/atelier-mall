import { i18n } from '@/plugins/vueI18n'

type I18nGlobalTranslation = {
  (key: string): string
  (key: string, locale: string): string
  (key: string, locale: string, list: unknown[]): string
  (key: string, locale: string, named: Record<string, unknown>): string
  (key: string, list: unknown[]): string
  (key: string, named: Record<string, unknown>): string
}

type I18nTranslationRestParameters = [string, any]

const getKey = (namespace: string | undefined, key: string) => {
  if (!namespace) {
    return key
  }
  if (key.startsWith(namespace)) {
    return key
  }
  return `${namespace}.${key}`
}

export const useI18n = (
  namespace?: string
): {
  t: I18nGlobalTranslation
} => {
  // 每次调用时读取 i18n：语言包热更新会重载 vueI18n 模块并把实例短暂清空。
  // 若在 setup 时把「实例不存在」的回退函数固定下来，菜单和用户菜单会一直显示原始 key。
  const tFn: I18nGlobalTranslation = (key: string, ...arg: any[]) => {
    if (!key) return ''
    if (!key.includes('.') && !namespace) return key
    const fullKey = getKey(namespace, key)
    const translate = i18n?.global?.t
    if (!translate) return fullKey
    return (translate as any)(fullKey, ...(arg as I18nTranslationRestParameters))
  }
  return {
    ...(i18n?.global ?? {}),
    t: tFn
  }
}

export const t = (key: string) => useI18n().t(key)
