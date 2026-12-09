<!-- 装修组件：区块标题 -->
<template>
  <view class="section-title">
    <view class="left">
      <view class="bar"></view>
      <text class="title">{{ data.title }}</text>
      <text class="sub" v-if="data.subtitle">{{ data.subtitle }}</text>
    </view>
    <view class="more" v-if="data.more && data.url" @tap="sheep.$router.go(data.url)">
      {{ data.more }} ›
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
  .section-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 24rpx 32rpx 16rpx;
  }
  .left { display: flex; align-items: center; }
  .bar {
    width: 6rpx;
    height: 28rpx;
    background: var(--v2-brand-olive, #70776b);
    border-radius: 3rpx;
    margin-right: 14rpx;
  }
  .title { font-size: 32rpx; color: var(--v2-text-primary, #332f2c); font-weight: 600; letter-spacing: 1rpx; font-family: var(--v2-font-serif); }
  .sub { font-size: 20rpx; color: var(--v2-text-muted, #8a827b); margin-left: 14rpx; }
  .more { font-size: 22rpx; color: var(--v2-text-secondary, #6e6761); }
</style>
