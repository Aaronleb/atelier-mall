<!-- 装修组件：品牌头部（品牌名 + 搜索 + 会员入口） -->
<template>
  <view class="brand-header">
    <view class="brand-row">
      <view class="brand-left">
        <text class="brand-en">ATELIER</text>
        <text class="brand-cn">品牌直营 · 臻选好物</text>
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
    font-size: 44rpx;
    letter-spacing: 8rpx;
    font-weight: 600;
    color: #16312b;
    font-family: 'Times New Roman', serif;
  }
  .brand-cn {
    margin-top: 4rpx;
    font-size: 20rpx;
    letter-spacing: 2rpx;
    color: #8c8478;
  }
  .brand-right {
    display: flex;
    align-items: center;
  }
  .icon-btn {
    width: 60rpx;
    height: 60rpx;
    border-radius: 50%;
    border: 1rpx solid rgba(22, 49, 43, 0.16);
    display: flex;
    align-items: center;
    justify-content: center;
    margin-left: 16rpx;
  }
  .icon-char {
    font-size: 30rpx;
    color: #16312b;
  }
  .search-pill {
    height: 76rpx;
    border-radius: 38rpx;
    background: #ffffff;
    border: 1rpx solid rgba(22, 49, 43, 0.1);
    display: flex;
    align-items: center;
    padding-left: 28rpx;
    padding-right: 10rpx;
  }
  .search-char {
    font-size: 28rpx;
    color: #9b9385;
    margin-right: 12rpx;
  }
  .search-text {
    flex: 1;
    font-size: 26rpx;
    color: #9b9385;
  }
  .search-btn {
    height: 56rpx;
    padding: 0 30rpx;
    border-radius: 28rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 24rpx;
    display: flex;
    align-items: center;
  }
</style>
