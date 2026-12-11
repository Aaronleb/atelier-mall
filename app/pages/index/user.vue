<!-- 个人中心：支持装修 + V2 会员资产与双轨推广隔离入口 -->
<template>
  <view class="v2-page user-apple-page">
    <s-layout
      title="我的"
      tabbar="/pages/index/user"
      navbar="custom"
      :bgStyle="template.page"
      :navbarStyle="template.navigationBar"
      onShareAppMessage
    >
    <s-block
      v-for="(item, index) in template.components"
      :key="index"
      :styles="item.property.style"
    >
      <s-block-item :type="item.id" :data="item.property" :styles="item.property.style" />
    </s-block>

    <!-- V2 会员服务与双轨推广隔离区（普通会员积分推荐 vs 审核通过团长现金佣金） -->
    <view class="v2-user-hub">
      <view class="v2-hub-section">
        <view class="v2-hub-header">
          <text class="v2-heading v2-hub-title">订单管理</text>
          <text class="v2-hub-more" @tap="go('/pages/order/list')">全部订单</text>
        </view>
        <view class="v2-order-list">
          <view class="v2-order-entry" @tap="go('/pages/order/list')">
            <view class="v2-order-leading">
              <view class="v2-order-icon">
                <image src="/static/icons/iconfont/order.svg" mode="aspectFit" aria-hidden="true" />
              </view>
              <view class="v2-order-copy">
                <text class="v2-hub-name">我的订单</text>
                <text class="v2-hub-desc">查看订单、物流与配送进度</text>
              </view>
            </view>
            <text class="v2-order-action">查看</text>
          </view>
          <view class="v2-order-entry" @tap="go('/pages/order/aftersale/list')">
            <view class="v2-order-leading">
              <view class="v2-order-icon">
                <image src="/static/icons/iconfont/after-sale.svg" mode="aspectFit" aria-hidden="true" />
              </view>
              <view class="v2-order-copy">
                <text class="v2-hub-name">售后记录</text>
                <text class="v2-hub-desc">查询退款与退货处理进度</text>
              </view>
            </view>
            <text class="v2-order-action">查看</text>
          </view>
        </view>
      </view>

      <view class="v2-hub-section v2-service-section">
        <view class="v2-hub-header">
          <text class="v2-heading v2-hub-title">会员服务</text>
          <text class="v2-hub-sub">为下一次小酌做好准备</text>
        </view>
        <view class="v2-hub-grid">
          <view class="v2-hub-card" @tap="go('/pages/user/wallet/score')">
            <view class="v2-hub-glyph">
              <image src="/static/icons/iconfont/points.svg" mode="aspectFit" aria-hidden="true" />
            </view>
            <text class="v2-hub-name">我的积分</text>
            <text class="v2-hub-desc">余额 {{ userInfo.point || 0 }}，可抵现</text>
          </view>
          <view class="v2-hub-card" @tap="go('/pages/gift/index')">
            <view class="v2-hub-glyph">
              <image src="/static/icons/iconfont/gift.svg" mode="aspectFit" aria-hidden="true" />
            </view>
            <text class="v2-hub-name">礼赠服务</text>
            <text class="v2-hub-desc">挑选佳酿，分享心意</text>
          </view>
          <view class="v2-hub-card" @tap="go('/pages/user/profile/index')">
            <view class="v2-hub-glyph">
              <image src="/static/icons/iconfont/wine-glass.svg" mode="aspectFit" aria-hidden="true" />
            </view>
            <text class="v2-hub-name">品鉴偏好</text>
            <text class="v2-hub-desc">记录喜欢的风味，可随时修改</text>
          </view>
          <view class="v2-hub-card" @tap="go('/pages/referral/index')">
            <view class="v2-hub-glyph">
              <image src="/static/icons/iconfont/share.svg" mode="aspectFit" aria-hidden="true" />
            </view>
            <text class="v2-hub-name">推荐有礼</text>
            <text class="v2-hub-desc">邀请新客，获得积分奖励</text>
          </view>
        </view>
      </view>

      <!-- 双轨身份隔离：仅审核通过团长展示团长推广中心；普通会员仅展示申请入口，不显示现金佣金/提现 -->
      <view class="v2-captain-banner" @tap="openCaptainEntry">
        <view class="v2-captain-left">
          <text class="v2-heading v2-captain-title">
            {{ isApprovedCaptain ? '团长推广中心' : '成为杯间酒里团长' }}
          </text>
          <text class="v2-captain-desc">
            {{ isApprovedCaptain ? '查看专属商品推广订单、佣金明细与结算进度' : captainStatusText }}
          </text>
        </view>
        <text class="v2-captain-action">
          {{ isApprovedCaptain ? '进入' : '去查看' }}
        </text>
      </view>
    </view>
    </s-layout>
  </view>
</template>

<script setup>
  import { computed, ref } from 'vue';
  import { onShow, onPageScroll, onPullDownRefresh } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import BrokerageApi from '@/sheep/api/trade/brokerage';

  // 隐藏原生tabBar
  uni.hideTabBar({
    fail: () => {},
  });

  const template = computed(() => sheep.$store('app').template.user);
  const userStore = sheep.$store('user');
  const userInfo = computed(() => userStore.userInfo || {});
  const isLogin = computed(() => userStore.isLogin);

  const captainApply = ref(null);
  const isApprovedCaptain = computed(
    () => isLogin.value && captainApply.value && captainApply.value.applyStatus === 'APPROVED',
  );
  const captainStatusText = computed(() => {
    const status = captainApply.value && captainApply.value.applyStatus;
    if (status === 'PENDING') return '团长申请审核中，通过后开放专属推广能力';
    if (status === 'REJECTED') return '上次申请未通过，点击查看原因或重新提交';
    if (status === 'DISABLED') return '团长资格已停用，仍可参与普通会员积分推荐';
    return '审核通过后解锁专属推广与佣金结算';
  });

  async function refreshCaptainStatus() {
    if (!isLogin.value) {
      captainApply.value = null;
      return;
    }
    try {
      const { code, data } = await BrokerageApi.getMyCaptainApply();
      captainApply.value = code === 0 ? data : null;
    } catch (e) {
      captainApply.value = null;
    }
  }

  function go(url) {
    sheep.$router.go(url);
  }

  function openCaptainEntry() {
    if (!isLogin.value) {
      userStore.setRedirectContext({ path: '/pages/commission/apply' });
      sheep.$router.go('/pages/index/login');
      return;
    }
    if (isApprovedCaptain.value) {
      sheep.$router.go('/pages/commission/index');
    } else {
      sheep.$router.go('/pages/commission/apply');
    }
  }

  onShow(() => {
    userStore.updateUserData();
    refreshCaptainStatus();
  });

  onPullDownRefresh(() => {
    userStore.updateUserData();
    refreshCaptainStatus();
    setTimeout(function () {
      uni.stopPullDownRefresh();
    }, 800);
  });

  onPageScroll(() => {});
</script>

<style lang="scss" scoped>
  /* Apple-inspired account skin; overrides stay local to this page. */
  .user-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #6e6e73;
    --v2-text-faint: #86868b;
    --v2-text-on-dark: #ffffff;
    --v2-text-on-dark-muted: #6e6e73;
    --v2-brand-forest: #263b32;
    --v2-brand-brass: #86868b;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.06);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);
    --v2-shadow-float: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .user-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .user-apple-page :deep(.ss-user-info-wrap) {
    padding-top: 24rpx;
    background: #f5f5f7 !important;
  }

  .user-apple-page :deep(.member-identity) {
    padding: 34rpx 30rpx 26rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .user-apple-page :deep(.member-identity::after) {
    display: none;
  }

  .user-apple-page :deep(.avatar-box) {
    border: 0;
    background: #f5f5f7;
  }

  .user-apple-page :deep(.nick-name) {
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-size: 38rpx;
    font-weight: 600;
    letter-spacing: 0;
  }

  .user-apple-page :deep(.member-welcome) {
    max-width: 240rpx;
    color: #6e6e73;
    font-size: 22rpx;
  }

  .user-apple-page :deep(.share-button) {
    border-radius: 50%;
    background: #f5f5f7;
    color: #1d1d1f;
  }

  .user-apple-page :deep(.member-identity__foot) {
    border-top-color: rgba(0, 0, 0, 0.06);
  }

  .user-apple-page :deep(.member-label),
  .user-apple-page :deep(.member-type) {
    color: #86868b;
  }

  .user-apple-page :deep(.bind-mobile-box) {
    border-radius: 24rpx;
    box-shadow: var(--v2-shadow-card);
  }

  .user-apple-page :deep(.bind-mobile-box .cicon-mobile-o),
  .user-apple-page :deep(.bind-mobile-box .mobile-title) {
    color: #1d1d1f;
  }

  .user-apple-page :deep(.bind-mobile-box .bind-btn) {
    border-radius: 999rpx;
    background: #263b32;
  }

  .v2-user-hub {
    margin: 28rpx 28rpx 56rpx;
  }

  .v2-hub-section + .v2-hub-section {
    margin-top: 32rpx;
  }

  .v2-hub-header {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    min-height: 52rpx;
    margin-bottom: 20rpx;
  }

  .v2-hub-title {
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-size: 34rpx;
    font-weight: 600;
    line-height: 1.25;
    letter-spacing: 0;
  }

  .v2-hub-sub,
  .v2-hub-more {
    color: #86868b;
    font-size: 21rpx;
    letter-spacing: 0;
  }

  .v2-hub-more {
    display: flex;
    align-items: center;
    align-self: center;
    min-height: 64rpx;
    padding-left: 20rpx;
    color: #263b32;
  }

  .v2-order-list {
    padding: 0 26rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .v2-order-entry {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 128rpx;
  }

  .v2-order-entry:not(:last-child) {
    border-bottom: 1rpx solid rgba(0, 0, 0, 0.06);
  }

  .v2-order-leading {
    display: flex;
    align-items: center;
    flex: 1;
    min-width: 0;
  }

  .v2-order-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: 64rpx;
    height: 64rpx;
    margin-right: 20rpx;
    border-radius: 50%;
    background: #f5f5f7;

    image {
      width: 34rpx;
      height: 34rpx;
    }
  }

  .v2-order-copy {
    display: flex;
    flex-direction: column;
    min-width: 0;
    padding-right: 20rpx;
  }

  .v2-order-action {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    min-width: 88rpx;
    min-height: 64rpx;
    padding: 0 20rpx;
    border-radius: 999rpx;
    background: #f5f5f7;
    color: #263b32;
    font-size: 23rpx;
  }

  .v2-hub-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16rpx;
  }

  .v2-hub-card {
    display: flex;
    flex-direction: column;
    justify-content: center;
    min-width: 0;
    min-height: 206rpx;
    padding: 26rpx 24rpx;
    box-sizing: border-box;
    border: 0;
    border-radius: 24rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .v2-hub-glyph {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 56rpx;
    height: 56rpx;
    margin-bottom: 18rpx;
    border: 0;
    border-radius: 50%;
    background: #f5f5f7;
    color: #263b32;

    image {
      width: 30rpx;
      height: 30rpx;
    }
  }

  .v2-hub-name {
    color: #1d1d1f;
    font-size: 28rpx;
    font-weight: 600;
    line-height: 1.4;
    letter-spacing: 0;
  }

  .v2-hub-desc {
    margin-top: 8rpx;
    color: #6e6e73;
    font-size: 22rpx;
    line-height: 1.5;
  }

  .v2-captain-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: var(--v2-touch-min);
    margin-top: 28rpx;
    padding: 30rpx 26rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .v2-captain-left {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    padding-right: 20rpx;
  }

  .v2-captain-title {
    margin-bottom: 8rpx;
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-size: 29rpx;
    font-weight: 600;
    line-height: 1.35;
    letter-spacing: 0;
  }

  .v2-captain-desc {
    color: #6e6e73;
    font-size: 22rpx;
    line-height: 1.5;
  }

  .v2-captain-action {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    min-width: 104rpx;
    min-height: 64rpx;
    padding: 0 20rpx;
    border-radius: 999rpx;
    background: #263b32;
    color: #ffffff;
    font-size: 23rpx;
    letter-spacing: 0;
  }

  .user-apple-page :deep(.u-tabbar__content) {
    background: rgba(255, 255, 255, 0.94) !important;
    box-shadow: 0 -1rpx 0 rgba(0, 0, 0, 0.06);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .user-apple-page :deep(.u-tabbar-item::before) {
    display: none;
  }

  .user-apple-page :deep(.u-tabbar-item__text) {
    color: #86868b !important;
    font-weight: 500;
    letter-spacing: 0;
  }

  .user-apple-page :deep(.u-tabbar-item--active .u-tabbar-item__text) {
    color: #263b32 !important;
    font-weight: 600;
  }

  .user-apple-page :deep(.u-tabbar-item:not(.u-tabbar-item--active) .u-page__item__slot-icon) {
    filter: grayscale(1);
    opacity: 0.65;
  }

  @media (max-width: 340px) {
    .v2-hub-sub {
      display: none;
    }

    .v2-hub-card {
      padding: 22rpx 18rpx;
    }

    .v2-order-list {
      padding: 0 20rpx;
    }

    .v2-order-action {
      min-width: 72rpx;
      padding: 0 16rpx;
    }
  }
</style>
