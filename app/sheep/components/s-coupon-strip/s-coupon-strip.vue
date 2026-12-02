<!-- 装修组件：优惠券条 -->
<template>
  <view class="coupon-strip">
    <view class="coupon" v-for="(item, index) in data.list" :key="index" @tap="take(item)">
      <view class="coupon-left">
        <view class="coupon-amount">
          <text class="unit">¥</text>
          <text class="num">{{ item.amount }}</text>
        </view>
        <text class="coupon-cond">{{ item.condition }}</text>
      </view>
      <view class="coupon-right">
        <text class="coupon-name">{{ item.name }}</text>
        <view class="coupon-take">领取</view>
      </view>
    </view>
  </view>
</template>

<script setup>
  const props = defineProps({
    data: { type: Object, default: () => ({}) },
  });
  function take(item) {
    uni.showToast({ title: item.name + ' 已领取', icon: 'none' });
  }
</script>

<style lang="scss" scoped>
  .coupon-strip {
    display: flex;
    padding: 0 24rpx;
  }
  .coupon {
    flex: 1;
    margin: 0 8rpx;
    background: linear-gradient(135deg, #fbf7ee 0%, #f3ecdd 100%);
    border: 1rpx solid rgba(201, 162, 39, 0.35);
    border-radius: 12rpx;
    padding: 16rpx 18rpx;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  .coupon-left {
    display: flex;
    flex-direction: column;
  }
  .coupon-amount {
    display: flex;
    align-items: baseline;
    color: #8a6d1f;
  }
  .unit { font-size: 20rpx; }
  .num { font-size: 40rpx; font-weight: 600; margin-left: 2rpx; }
  .coupon-cond { font-size: 18rpx; color: #a3946f; margin-top: 2rpx; }
  .coupon-right { display: flex; flex-direction: column; align-items: flex-end; }
  .coupon-name { font-size: 18rpx; color: #6b6355; margin-bottom: 8rpx; }
  .coupon-take {
    font-size: 20rpx;
    color: #f7f4ee;
    background: #16312b;
    border-radius: 20rpx;
    padding: 4rpx 16rpx;
  }
</style>
