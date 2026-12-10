<!-- 免阻断登录页与协议留痕（V2 FR-020，兼容微信公众号登录回调） -->
<template>
  <view class="login-page">
    <view v-if="state.callbackMode" class="callback-box">
      <view class="callback-title">{{ state.callbackMessage }}</view>
      <view v-if="state.disabledAccount" class="alert-box alert-danger">
        <view class="alert-title">账号当前不可用（已禁用）</view>
        <view class="alert-desc">您的账号已被管理员限制使用，无法通过其他入口绕过限制。如有疑问请联系客服处理。</view>
      </view>
      <view v-else-if="state.errorMessage" class="alert-box alert-warn">
        <view class="alert-title">登录未完成</view>
        <view class="alert-desc">{{ state.errorMessage }}</view>
      </view>
      <view v-if="state.disabledAccount || state.errorMessage" class="action-group">
        <button v-if="!state.disabledAccount" class="primary-btn" @tap="retryLogin">重试登录</button>
        <button class="ghost-btn" @tap="continueBrowse">返回首页继续公开浏览</button>
      </view>
    </view>

    <view v-else class="card">
      <view class="brand-title">杯间酒里 · 会员身份确认</view>
      <view class="brand-sub">公开浏览商品无需登录；仅在结算、订单、积分、资料或推荐等环节需要会员身份。</view>

      <view class="notice-list">
        <view class="notice-item">• 手机号非商城主动必填项，仅在配送、支付或平台必要场景下按用途说明采集。</view>
        <view class="notice-item">• 您可拒绝非必要授权，随时返回商城继续浏览公开商品。</view>
        <view class="notice-item">• 登录成功后将自动返回您登录前的商品/结算任务，不丢失来源与上下文。</view>
      </view>

      <view v-if="state.disabledAccount" class="alert-box alert-danger">
        <view class="alert-title">账号已被禁用</view>
        <view class="alert-desc">当前账号状态不可使用，请联系在线客服核查，勿重复切换入口尝试。</view>
      </view>
      <view v-else-if="state.errorMessage" class="alert-box alert-warn">
        <view class="alert-title">{{ state.errorMessage }}</view>
      </view>

      <view class="consent-row" @tap="state.agreed = !state.agreed">
        <view class="checkbox" :class="{ checked: state.agreed }">{{ state.agreed ? '✓' : '' }}</view>
        <view class="consent-text">
          我已年满 18 周岁，已阅读并同意
          <text class="link" @tap.stop="openDoc('/pages/public/agreement')">《用户协议》(V2.0)</text>
          与
          <text class="link" @tap.stop="openDoc('/pages/public/privacy')">《隐私政策》(V2.0)</text>
        </view>
      </view>

      <button class="primary-btn" :disabled="state.loading" @tap="onWechatLogin">
        {{ state.loading ? '处理中...' : '同意并快捷登录' }}
      </button>
      <button class="ghost-btn" @tap="continueBrowse">暂不登录，继续公开浏览</button>
    </view>
  </view>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import AuthUtil from '@/sheep/api/member/auth';

  const AGREEMENT_VERSION = 'V2.0';
  const PRIVACY_VERSION = 'V2.0';

  const state = reactive({
    callbackMode: false,
    callbackMessage: '正在完成安全登录...',
    loading: false,
    agreed: false,
    disabledAccount: false,
    errorMessage: '',
    lastOptions: {},
  });

  onLoad(async (options = {}) => {
    // #ifdef H5
    new URLSearchParams(location.search).forEach((value, key) => {
      options[key] = value;
    });
    state.lastOptions = options;
    const event = options.event;
    const code = options.code;
    const stateParam = options.state;
    if (event === 'login' || event === 'bind') {
      state.callbackMode = true;
      await handleOAuthCallback(event, code, stateParam);
    }
    // #endif
  });

  async function handleOAuthCallback(event, code, stateParam) {
    state.disabledAccount = false;
    state.errorMessage = '';
    try {
      let res;
      if (event === 'login') {
        res = await sheep.$platform.useProvider().login(code, stateParam);
      } else if (event === 'bind') {
        res = await sheep.$platform.useProvider().bind(code, stateParam);
      }
      if (res && res.code === 1004003001) {
        state.disabledAccount = true;
        state.callbackMessage = '账号已禁用';
        return;
      }
      await recordConsentSafe(event === 'login' ? 'SOCIAL_LOGIN' : 'BIND');
      restorePreviousTask();
    } catch (err) {
      if (err && err.code === 1004003001) {
        state.disabledAccount = true;
        state.callbackMessage = '账号已禁用';
      } else {
        state.errorMessage = (err && err.msg) || '授权已取消或登录服务暂不可用，请重试';
        state.callbackMessage = '登录未完成';
      }
    }
  }

  async function onWechatLogin() {
    if (!state.agreed) {
      sheep.$helper.toast('请先勾选并确认成年声明与用户协议、隐私政策');
      return;
    }
    state.loading = true;
    state.disabledAccount = false;
    state.errorMessage = '';
    try {
      const res = await sheep.$platform.useProvider().login();
      if (res && res.code === 1004003001) {
        state.disabledAccount = true;
        return;
      }
      if (res === false) {
        state.errorMessage = '您已取消授权，可随时重试或继续浏览公开商品';
        return;
      }
      await recordConsentSafe('LOGIN');
      restorePreviousTask();
    } catch (err) {
      if (err && err.code === 1004003001) {
        state.disabledAccount = true;
      } else {
        state.errorMessage = (err && err.msg) || '登录未完成，请稍后重试';
      }
    } finally {
      state.loading = false;
    }
  }

  async function recordConsentSafe(scene) {
    try {
      await sheep.$request({
        url: '/member/auth/consent',
        method: 'POST',
        data: {
          agreementVersion: AGREEMENT_VERSION,
          privacyVersion: PRIVACY_VERSION,
          adultConfirmed: true,
          consentScene: scene,
        },
        custom: { showError: false, showLoading: false },
      });
    } catch (_) {
      // 协议留痕不阻断主登录跳转
    }
  }

  function restorePreviousTask() {
    const userStore = sheep.$store('user');
    const redirectCtx = userStore && typeof userStore.consumeRedirectContext === 'function'
      ? userStore.consumeRedirectContext()
      : null;
    if (redirectCtx && redirectCtx.path) {
      sheep.$router.redirect(redirectCtx.path, redirectCtx.params || {});
      return;
    }
    const returnUrl = uni.getStorageSync('returnUrl');
    if (returnUrl) {
      uni.removeStorage({ key: 'returnUrl' });
      // #ifdef H5
      location.replace(returnUrl);
      return;
      // #endif
    }
    continueBrowse();
  }

  function retryLogin() {
    if (state.callbackMode && state.lastOptions.event) {
      handleOAuthCallback(state.lastOptions.event, state.lastOptions.code, state.lastOptions.state);
    } else {
      onWechatLogin();
    }
  }

  function openDoc(path) {
    sheep.$router.go(path);
  }

  function continueBrowse() {
    uni.switchTab({ url: '/pages/index/index' });
  }
</script>

<style lang="scss" scoped>
  .login-page {
    min-height: 100vh;
    padding: 40rpx 32rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .card,
  .callback-box {
    padding: 40rpx 32rpx;
    border-radius: 24rpx;
    background: #ffffff;
  }

  .brand-title,
  .callback-title {
    font-size: 36rpx;
    font-weight: 600;
    color: #16312b;
  }

  .brand-sub {
    margin-top: 12rpx;
    font-size: 24rpx;
    line-height: 1.6;
    color: var(--v2-text-secondary, #605a54);
  }

  .notice-list {
    margin-top: 24rpx;
    padding: 20rpx;
    border-radius: 16rpx;
    background: #f7f4ee;
  }

  .notice-item {
    font-size: 22rpx;
    line-height: 1.7;
    color: #4a5551;
  }

  .alert-box {
    margin-top: 24rpx;
    padding: 20rpx;
    border-radius: 14rpx;

    .alert-title {
      font-size: 26rpx;
      font-weight: 600;
    }

    .alert-desc {
      margin-top: 8rpx;
      font-size: 22rpx;
      line-height: 1.6;
    }
  }

  .alert-danger {
    background: #fef2f2;
    color: #b91c1c;
  }

  .alert-warn {
    background: #fffbeb;
    color: #92400e;
  }

  .consent-row {
    display: flex;
    align-items: flex-start;
    margin-top: 28rpx;
  }

  .checkbox {
    width: 34rpx;
    height: 34rpx;
    margin-right: 14rpx;
    margin-top: 4rpx;
    border: 2rpx solid #16312b;
    border-radius: 8rpx;
    text-align: center;
    line-height: 30rpx;
    font-size: 22rpx;
    color: #ffffff;
    flex-shrink: 0;

    &.checked {
      background: #16312b;
    }
  }

  .consent-text {
    font-size: 23rpx;
    line-height: 1.6;
    color: #555555;
  }

  .link {
    color: #16312b;
    text-decoration: underline;
  }

  .action-group {
    margin-top: 28rpx;
  }

  .primary-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 32rpx;
    border-radius: 44rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 30rpx;
  }

  .ghost-btn {
    height: 84rpx;
    line-height: 84rpx;
    margin-top: 18rpx;
    border-radius: 42rpx;
    background: transparent;
    border: 2rpx solid #16312b;
    color: #16312b;
    font-size: 28rpx;
  }
</style>
