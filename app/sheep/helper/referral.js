import ReferralApi from '@/sheep/api/trade/referral';

const PENDING_REF_CODE_KEY = 'pendingRefCode';
const BINDING_LOCK_KEY = 'pendingRefCodeBindingAt';
const BINDING_LOCK_TTL = 30 * 1000;

// 并发保护：首页 onLoad 与登录回调可能同时触发补绑，避免重复请求
let bindingPromise = null;

/**
 * 缓存推荐入口码。登录前从分享链接/二维码进入时先保存，注册/登录后补绑。
 */
export function rememberRefCode(entryCode) {
  if (!entryCode) {
    return;
  }
  uni.setStorageSync(PENDING_REF_CODE_KEY, entryCode);
}

/**
 * 登录后补绑推荐关系。失败（重复绑定/非新客/无效码）静默忽略，不阻断登录主流程。
 */
export function bindPendingReferral() {
  if (bindingPromise) {
    return bindingPromise;
  }
  const entryCode = uni.getStorageSync(PENDING_REF_CODE_KEY);
  if (!entryCode) {
    return Promise.resolve(false);
  }
  const lockAt = Number(uni.getStorageSync(BINDING_LOCK_KEY) || 0);
  if (lockAt && Date.now() - lockAt < BINDING_LOCK_TTL) {
    return Promise.resolve(false);
  }
  uni.setStorageSync(BINDING_LOCK_KEY, Date.now());
  bindingPromise = ReferralApi.bindReferral({ entryCode })
    .then((res) => {
      if (res && res.code === 0) {
        uni.removeStorageSync(PENDING_REF_CODE_KEY);
        return true;
      }
      return false;
    })
    .catch(() => false)
    .finally(() => {
      bindingPromise = null;
      uni.removeStorageSync(BINDING_LOCK_KEY);
    });
  return bindingPromise;
}

export default {
  rememberRefCode,
  bindPendingReferral,
};
