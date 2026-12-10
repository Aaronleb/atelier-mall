<!-- 装修组件：区块标题（英文眉题 + 中文标题 + 更多） -->
<template>
  <view class="section-title">
    <view class="section-title__left">
      <text class="section-title__title">{{ data.title }}</text>
      <view v-if="data.subtitle" class="section-title__rule"></view>
      <text v-if="data.subtitle" class="section-title__sub">{{ data.subtitle }}</text>
    </view>
    <view
      v-if="data.more && data.url"
      class="section-title__more"
      hover-class="section-title__more--hover"
      @tap="sheep.$router.go(data.url)"
    >
      <text>{{ data.more }}</text>
      <text class="section-title__arrow">›</text>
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
    align-items: flex-end;
    justify-content: space-between;
    padding: 48rpx var(--v2-gutter) 24rpx;
  }

  .section-title__left {
    display: flex;
    align-items: baseline;
    flex: 1;
    min-width: 0;
  }

  .section-title__title {
    flex-shrink: 0;
    font-family: var(--v2-font-serif);
    font-size: 38rpx;
    line-height: 1.25;
    font-weight: var(--v2-fw-medium);
    color: var(--v2-text-primary);
    letter-spacing: 2rpx;
  }

  /* 中文标题与英文副题之间用一根短细线过渡，替代堆叠式眉题 */
  .section-title__rule {
    width: 24rpx;
    height: 2rpx;
    background-color: var(--v2-brand-brass);
    margin: 0 16rpx;
    transform: translateY(-6rpx);
    flex-shrink: 0;
  }

  .section-title__sub {
    font-size: var(--v2-fs-eyebrow);
    line-height: 1.2;
    font-weight: var(--v2-fw-medium);
    letter-spacing: var(--v2-ls-wider);
    text-transform: uppercase;
    color: var(--v2-text-muted);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .section-title__more {
    display: flex;
    align-items: center;
    min-height: 64rpx;
    padding-left: 20rpx;
    font-size: var(--v2-fs-caption);
    color: var(--v2-text-secondary);
    letter-spacing: 1rpx;
  }

  .section-title__more--hover {
    color: var(--v2-text-primary);
  }

  .section-title__arrow {
    margin-left: 6rpx;
    font-size: 26rpx;
    line-height: 1;
  }
</style>
