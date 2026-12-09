<!-- 装修组件：会员权益卡 -->
<template>
  <view class="member-wrap">
    <view class="member-card" @tap="sheep.$router.go('/pages/index/user')">
      <view class="member-top">
        <view>
          <view class="member-title">杯间酒里会员</view>
          <view class="member-sub">积分抵现 · 生日礼遇 · 专属客服</view>
        </view>
        <view class="member-btn">查看权益</view>
      </view>
      <view class="member-stats">
        <view class="stat" v-for="(item, index) in data.stats" :key="index">
          <text class="stat-num">{{ item.value }}</text>
          <text class="stat-label">{{ item.label }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  const props = defineProps({
    data: { type: Object, default: () => ({}) },
  });
</script>

<style lang="scss" scoped>
  .member-wrap { padding: 8rpx 32rpx 0; }
  .member-card {
    border-radius: 20rpx;
    padding: 28rpx 32rpx 24rpx;
    background: linear-gradient(135deg, var(--v2-brand-olive, #70776b) 0%, var(--v2-brand-olive-dark, #545a50) 100%);
    box-shadow: 0 10rpx 24rpx rgba(84, 90, 80, 0.16);
  }
  .member-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .member-title {
    font-size: 30rpx;
    color: var(--v2-text-inverse, #f9f7f5);
    letter-spacing: 2rpx;
    font-family: var(--v2-font-serif);
  }
  .member-sub {
    margin-top: 8rpx;
    font-size: 20rpx;
    color: rgba(249, 247, 245, 0.72);
  }
  .member-btn {
    font-size: 22rpx;
    color: var(--v2-text-inverse, #f9f7f5);
    border: 1rpx solid rgba(249, 247, 245, 0.45);
    border-radius: 24rpx;
    padding: 8rpx 20rpx;
  }
  .member-stats {
    display: flex;
    margin-top: 28rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid rgba(249, 247, 245, 0.16);
  }
  .stat {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  .stat-num { font-size: 34rpx; color: var(--v2-text-inverse, #f9f7f5); font-weight: 600; }
  .stat-label { margin-top: 4rpx; font-size: 20rpx; color: rgba(249, 247, 245, 0.68); }
</style>
