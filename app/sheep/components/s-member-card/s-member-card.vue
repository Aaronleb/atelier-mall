<!-- 装修组件：会员权益卡 -->
<template>
  <view class="member-wrap">
    <view class="member-card" @tap="sheep.$router.go('/pages/index/user')">
      <view class="member-top">
        <view>
          <view class="member-title">ATELIER 黑金会员</view>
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
    background: linear-gradient(135deg, #1d3a33 0%, #12251f 100%);
    box-shadow: 0 12rpx 30rpx rgba(22, 49, 43, 0.18);
  }
  .member-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .member-title {
    font-size: 30rpx;
    color: #f3ecdd;
    letter-spacing: 2rpx;
  }
  .member-sub {
    margin-top: 8rpx;
    font-size: 20rpx;
    color: rgba(243, 236, 221, 0.6);
  }
  .member-btn {
    font-size: 22rpx;
    color: #c9a227;
    border: 1rpx solid rgba(201, 162, 39, 0.5);
    border-radius: 24rpx;
    padding: 8rpx 20rpx;
  }
  .member-stats {
    display: flex;
    margin-top: 28rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid rgba(243, 236, 221, 0.12);
  }
  .stat {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  .stat-num { font-size: 34rpx; color: #f3ecdd; font-weight: 600; }
  .stat-label { margin-top: 4rpx; font-size: 20rpx; color: rgba(243, 236, 221, 0.55); }
</style>
