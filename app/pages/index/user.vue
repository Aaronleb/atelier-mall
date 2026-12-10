<!-- 个人中心：支持装修 + V2 会员资产与双轨推广隔离入口 -->
<template>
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
  .v2-user-hub {
    margin: 42rpx var(--v2-gutter) 56rpx;
  }

  .v2-hub-section + .v2-hub-section {
    margin-top: 42rpx;
  }

  .v2-hub-header {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    min-height: 52rpx;
    margin-bottom: 20rpx;
  }

  .v2-hub-title {
    font-family: var(--v2-font-serif);
    font-size: 34rpx;
    line-height: 1.25;
    font-weight: var(--v2-fw-medium);
    letter-spacing: 2rpx;
    color: var(--v2-text-primary);
  }

  .v2-hub-sub,
  .v2-hub-more {
    font-size: 21rpx;
    letter-spacing: 1rpx;
    color: var(--v2-text-muted);
  }

  .v2-hub-more {
    display: flex;
    align-items: center;
    align-self: center;
    min-height: 64rpx;
    padding-left: 20rpx;
    color: var(--v2-brand-forest);
  }

  .v2-order-list {
    padding: 0 26rpx;
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: 8rpx 24rpx 24rpx 24rpx;
    background: var(--v2-bg-card);
  }

  .v2-order-entry {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 128rpx;
  }

  .v2-order-entry:not(:last-child) {
    border-bottom: 1rpx solid var(--v2-border-subtle);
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
    background: var(--v2-bg-olive-tint);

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
    border-radius: 12rpx;
    background: var(--v2-bg-olive-tint);
    color: var(--v2-brand-forest);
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
    padding: 24rpx;
    box-sizing: border-box;
    background-color: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: 20rpx;
  }

  .v2-hub-glyph {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52rpx;
    height: 52rpx;
    margin-bottom: 18rpx;
    border: 1rpx solid var(--v2-brand-brass);
    border-radius: 50%;
    color: var(--v2-brand-forest);
    font-family: var(--v2-font-serif);
    font-size: 25rpx;
    line-height: 1;

    image {
      width: 30rpx;
      height: 30rpx;
    }
  }

  .v2-hub-name {
    font-size: var(--v2-fs-base);
    line-height: 1.4;
    font-weight: var(--v2-fw-medium);
    letter-spacing: 1rpx;
    color: var(--v2-text-primary);
  }

  .v2-hub-desc {
    margin-top: 8rpx;
    font-size: 22rpx;
    line-height: 1.5;
    color: var(--v2-text-muted);
  }

  .v2-captain-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 24rpx;
    padding: 28rpx 26rpx;
    min-height: var(--v2-touch-min);
    background-color: var(--v2-bg-olive-tint);
    border-left: 5rpx solid var(--v2-brand-brass);
    border-radius: 6rpx 20rpx 20rpx 20rpx;
  }

  .v2-captain-left {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    padding-right: 20rpx;
  }

  .v2-captain-title {
    font-family: var(--v2-font-serif);
    font-size: 29rpx;
    line-height: 1.35;
    font-weight: var(--v2-fw-medium);
    letter-spacing: 1.5rpx;
    color: var(--v2-brand-forest);
    margin-bottom: 8rpx;
  }

  .v2-captain-desc {
    font-size: 22rpx;
    line-height: 1.5;
    color: var(--v2-text-secondary);
  }

  .v2-captain-action {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    min-width: 104rpx;
    min-height: 64rpx;
    font-size: 23rpx;
    letter-spacing: 1rpx;
    color: var(--v2-text-on-dark);
    background-color: var(--v2-brand-forest);
    border-radius: 12rpx;
  }

  @media (max-width: 340px) {
    .v2-hub-sub {
      display: none;
    }

    .v2-hub-card {
      padding: 20rpx;
    }
  }
</style>
