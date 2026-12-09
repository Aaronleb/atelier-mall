<!-- 装修组件：品牌头部（品牌名 + 搜索 + 会员入口） -->
<template>
  <view class="brand-header">
    <view class="brand-row">
      <view class="brand-left">
        <text class="brand-en">杯间酒里</text>
        <text class="brand-cn">品牌直营 · 低度微醺精选</text>
      </view>
      <view class="brand-right">
        <view class="icon-btn" @tap="sheep.$router.go('/pages/index/search')">
          <text class="icon-char">⌕</text>
        </view>
        <view class="icon-btn" @tap="sheep.$router.go('/pages/index/user')">
          <text class="icon-char">☺</text>
        </view>
      </view>
    </view>
    <view class="search-pill" @tap="sheep.$router.go('/pages/index/search')">
      <text class="search-char">⌕</text>
      <text class="search-text">{{ data.placeholder || '搜索品牌好物' }}</text>
      <view class="search-btn">搜索</view>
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
  .brand-header {
    padding: 0 32rpx 20rpx;
  }
  .brand-row {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    padding: 8rpx 0 20rpx;
  }
  .brand-left {
    display: flex;
    flex-direction: column;
  }
  .brand-en {
    font-size: 40rpx;
    letter-spacing: 6rpx;
    font-weight: 600;
    color: var(--v2-text-primary, #332f2c);
    font-family: var(--v2-font-serif);
  }
  .brand-cn {
    margin-top: 4rpx;
    font-size: 20rpx;
    letter-spacing: 2rpx;
    color: var(--v2-text-secondary, #6e6761);
  }
  .brand-right {
    display: flex;
    align-items: center;
  }
  .icon-btn {
    width: 60rpx;
    height: 60rpx;
    border-radius: 50%;
    border: 1rpx solid var(--v2-border-strong, #cfc6ba);
    display: flex;
    align-items: center;
    justify-content: center;
    margin-left: 16rpx;
  }
  .icon-char {
    font-size: 30rpx;
    color: var(--v2-brand-olive-dark, #545a50);
  }
  .search-pill {
    height: 76rpx;
    border-radius: 38rpx;
    background: var(--v2-bg-card, #ffffff);
    border: 1rpx solid var(--v2-border-subtle, #e7e1d8);
    display: flex;
    align-items: center;
    padding-left: 28rpx;
    padding-right: 10rpx;
  }
  .search-char {
    font-size: 28rpx;
    color: var(--v2-text-muted, #8a827b);
    margin-right: 12rpx;
  }
  .search-text {
    flex: 1;
    font-size: 26rpx;
    color: var(--v2-text-muted, #8a827b);
  }
  .search-btn {
    height: 56rpx;
    padding: 0 30rpx;
    border-radius: 28rpx;
    background: var(--v2-brand-olive, #70776b);
    color: var(--v2-text-inverse, #f9f7f5);
    font-size: 24rpx;
    display: flex;
    align-items: center;
  }
</style>
