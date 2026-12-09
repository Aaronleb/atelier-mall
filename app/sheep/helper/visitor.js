const VISITOR_ID_KEY = 'mall_visitor_id';

/**
 * 获取或生成匿名访客标识。
 * 用于商品专属入口访问、注册前来源/入口归因的跨请求关联。
 */
export function getOrCreateVisitorId() {
  let visitorId = uni.getStorageSync(VISITOR_ID_KEY);
  if (visitorId) {
    return visitorId;
  }
  visitorId = `v_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 10)}`;
  uni.setStorageSync(VISITOR_ID_KEY, visitorId);
  return visitorId;
}

export default {
  getOrCreateVisitorId,
};
