<!-- 装修组件：品牌头部（品牌字标 + 会员入口 + 搜索） -->
<template>
  <view class="brand-header" :style="headerStyle">
    <view class="brand-row" :style="brandRowStyle">
      <view class="brand-lockup">
        <view class="brand-name-row">
          <text class="brand-name">杯间酒里</text>
          <text class="brand-latin">ATELIER</text>
        </view>
        <text class="brand-tagline">品牌直营，低度微醺精选</text>
      </view>
      <view
        class="member-entry"
        hover-class="member-entry--hover"
        role="button"
        aria-label="进入个人中心"
        @tap="sheep.$router.go('/pages/index/user')"
      >
        <image class="member-icon" src="/static/icons/iconfont/user.svg" mode="aspectFit" aria-hidden="true" />
      </view>
    </view>

    <view
      class="search-pill"
      hover-class="search-pill--hover"
      role="button"
      aria-label="搜索商品"
      @tap="sheep.$router.go('/pages/index/search')"
    >
      <image class="search-icon" src="/static/icons/iconfont/search.svg" mode="aspectFit" aria-hidden="true" />
      <text class="search-placeholder">{{ data.placeholder || '搜索酒款、风味或产区' }}</text>
      <text class="search-action">搜索</text>
    </view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { computed } from 'vue';

  const props = defineProps({
    data: { type: Object, default: () => ({}) },
  });

  // 沉浸式装修页里，品牌头部就是页面顶部导航：需要自己避开状态栏与微信胶囊按钮
  const statusBarHeight = Number(sheep.$platform.device.statusBarHeight || 0);
  const headerStyle = computed(() => {
    return statusBarHeight > 0 ? { paddingTop: `${statusBarHeight}px` } : {};
  });

  const brandRowStyle = computed(() => {
    let paddingRight = 0;
    // #ifdef MP
    const capsule = sheep.$platform.capsule || {};
    const windowWidth = Number(sheep.$platform.device.windowWidth || 0);
    if (windowWidth > 0 && Number(capsule.left) > 0) {
      // 页面左右安全边距 --v2-gutter = 32rpx，换算成 px
      const gutter = (windowWidth / 750) * 32;
      // 让右侧会员入口停在胶囊按钮左侧，并保留 8px 间距
      paddingRight = Math.max(0, windowWidth - Number(capsule.left) + 8 - gutter);
    }
    // #endif
    return paddingRight > 0 ? { paddingRight: `${paddingRight}px` } : {};
  });
</script>

<style lang="scss" scoped>
  .brand-header {
    padding: 0 var(--v2-gutter) var(--v2-space-md);
  }

  .brand-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: var(--v2-space-xs) 0 28rpx;
  }

  .brand-lockup {
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  .brand-name-row {
    display: flex;
    align-items: baseline;
  }

  .brand-name {
    font-family: var(--v2-font-serif);
    font-size: 48rpx;
    line-height: 1.1;
    font-weight: var(--v2-fw-medium);
    color: var(--v2-text-primary);
    letter-spacing: 6rpx;
  }

  .brand-latin {
    margin-left: 16rpx;
    padding-left: 16rpx;
    border-left: 1rpx solid var(--v2-brand-brass);
    font-size: 18rpx;
    line-height: 1;
    color: var(--v2-brand-brass);
    letter-spacing: 4rpx;
  }

  .brand-tagline {
    margin-top: 14rpx;
    font-size: 22rpx;
    line-height: 1.4;
    color: var(--v2-text-muted);
    letter-spacing: 2rpx;
  }

  .member-entry {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: var(--v2-touch-min);
    height: var(--v2-touch-min);
    margin-left: 20rpx;
    border-radius: 50%;
    border: 1rpx solid var(--v2-border-strong);
    background-color: transparent;
    transition: background-color 0.2s ease;
  }

  .member-entry--hover {
    background-color: var(--v2-bg-olive-tint);
  }

  .member-icon {
    width: 32rpx;
    height: 32rpx;
  }

  .search-pill {
    display: flex;
    align-items: center;
    min-height: var(--v2-touch-min);
    padding: 10rpx 12rpx 10rpx 26rpx;
    box-sizing: border-box;
    border-radius: var(--v2-radius-md);
    background-color: var(--v2-bg-card);
    box-shadow: var(--v2-shadow-card);
    transition: background-color 0.2s ease;
  }

  .search-pill--hover {
    background-color: var(--v2-bg-olive-tint);
  }

  .search-icon {
    width: 30rpx;
    height: 30rpx;
    margin-right: 18rpx;
  }

  .search-placeholder {
    flex: 1;
    min-width: 0;
    font-size: var(--v2-fs-sm);
    color: var(--v2-text-muted);
    letter-spacing: 1rpx;
  }

  .search-action {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 104rpx;
    min-height: 64rpx;
    margin-left: 16rpx;
    border-radius: 12rpx;
    background: var(--v2-brand-forest);
    color: var(--v2-text-on-dark);
    font-size: 24rpx;
    font-weight: var(--v2-fw-medium);
    letter-spacing: 2rpx;
  }

  @media (max-width: 340px) {
    .brand-latin {
      display: none;
    }
  }
</style>
