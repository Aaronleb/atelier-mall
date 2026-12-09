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
      <view class="v2-hub-header">
        <text class="v2-heading v2-hub-title">会员专属服务</text>
        <text class="v2-hub-sub">积分 · 礼赠 · 偏好资料 · 推荐</text>
      </view>
      <view class="v2-hub-grid">
        <view class="v2-hub-card" @tap="go('/pages/order/list')">
          <text class="v2-hub-name">我的订单</text>
          <text class="v2-hub-desc">查看订单、物流与售后</text>
        </view>
        <view class="v2-hub-card" @tap="go('/pages/order/aftersale/list')">
          <text class="v2-hub-name">售后记录</text>
          <text class="v2-hub-desc">退款、退货进度查询</text>
        </view>
        <view class="v2-hub-card" @tap="go('/pages/user/wallet/score')">
          <text class="v2-hub-name">我的积分</text>
          <text class="v2-hub-desc">余额 {{ userInfo.point || 0 }} · 100积分=10元</text>
        </view>
        <view class="v2-hub-card" @tap="go('/pages/gift/index')">
          <text class="v2-hub-name">我的礼赠</text>
          <text class="v2-hub-desc">查看送礼与收礼进度</text>
        </view>
        <view class="v2-hub-card" @tap="go('/pages/user/profile/index')">
          <text class="v2-hub-name">品鉴偏好</text>
          <text class="v2-hub-desc">自愿完善，可随时修改</text>
        </view>
        <view class="v2-hub-card" @tap="go('/pages/referral/index')">
          <text class="v2-hub-name">推荐有礼</text>
          <text class="v2-hub-desc">单层邀请新客获积分奖励</text>
        </view>
      </view>

      <!-- 双轨身份隔离：仅审核通过团长展示团长推广中心；普通会员仅展示申请入口，不显示现金佣金/提现 -->
      <view class="v2-captain-banner" @tap="openCaptainEntry">
        <view class="v2-captain-left">
          <text class="v2-heading v2-captain-title">
            {{ isApprovedCaptain ? '团长推广中心' : '成为杯间酒里团长' }}
          </text>
          <text class="v2-captain-desc">
            {{
              isApprovedCaptain
                ? '查看专属商品推广订单、佣金明细与结算进度'
                : captainStatusText
            }}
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
    margin: 24rpx 28rpx 48rpx;
    padding: 28rpx;
    background-color: var(--v2-bg-card, #ffffff);
    border-radius: var(--v2-radius-md, 16rpx);
    border: 1rpx solid var(--v2-border-subtle, #e7e1d8);
  }
  .v2-hub-header {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    margin-bottom: 24rpx;
  }
  .v2-hub-title {
    font-size: 30rpx;
    color: var(--v2-text-primary, #332f2c);
  }
  .v2-hub-sub {
    font-size: 22rpx;
    color: var(--v2-text-muted, #8a827b);
  }
  .v2-hub-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 18rpx;
    margin-bottom: 24rpx;
  }
  .v2-hub-card {
    padding: 24rpx 20rpx;
    min-height: var(--v2-touch-min, 88rpx);
    background-color: var(--v2-bg-page, #f9f7f5);
    border-radius: var(--v2-radius-sm, 8rpx);
    display: flex;
    flex-direction: column;
    justify-content: center;
  }
  .v2-hub-name {
    font-size: 28rpx;
    font-weight: 500;
    color: var(--v2-text-primary, #332f2c);
    margin-bottom: 8rpx;
  }
  .v2-hub-desc {
    font-size: 22rpx;
    color: var(--v2-text-secondary, #6e6761);
  }
  .v2-captain-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 24rpx;
    min-height: var(--v2-touch-min, 88rpx);
    background-color: var(--v2-bg-olive-tint, #eef0ec);
    border-radius: var(--v2-radius-sm, 8rpx);
    border: 1rpx solid var(--v2-brand-olive-light, #8d9488);
  }
  .v2-captain-left {
    display: flex;
    flex-direction: column;
    flex: 1;
    padding-right: 16rpx;
  }
  .v2-captain-title {
    font-size: 28rpx;
    color: var(--v2-brand-olive-dark, #545a50);
    margin-bottom: 6rpx;
  }
  .v2-captain-desc {
    font-size: 22rpx;
    color: var(--v2-text-secondary, #6e6761);
  }
  .v2-captain-action {
    font-size: 24rpx;
    color: var(--v2-text-inverse, #f9f7f5);
    background-color: var(--v2-brand-olive, #70776b);
    padding: 10rpx 24rpx;
    border-radius: var(--v2-radius-pill, 999rpx);
  }
</style>
