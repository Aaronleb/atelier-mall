<template>
  <view class="detail-content-card">
    <view class="card-header ss-flex ss-col-center ss-m-b-30 ss-m-l-20">
      <view class="line"></view>
      <view class="title ss-m-l-20 ss-m-r-20">详情</view>
    </view>
    <view class="card-content">
      <mp-html :content="content"></mp-html>
    </view>
  </view>
</template>

<script setup>
  const props = defineProps({
    content: {
      type: String,
      default: '',
    },
  });
</script>

<style lang="scss" scoped>
  .detail-content-card {
    margin: 20rpx 28rpx 32rpx;
    padding: 30rpx 28rpx;
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: 8rpx 24rpx 24rpx 24rpx;
    background: var(--v2-bg-card);

    .card-header {
      .line {
        width: 28rpx;
        height: 1px;
        background: var(--v2-border-strong, #d3cabd);
        border-radius: 0;
      }

      .title {
        font-family: var(--v2-font-serif, serif);
        font-size: 32rpx;
        font-weight: 500;
        letter-spacing: 2rpx;
        line-height: 1.3;
        color: var(--v2-text-primary, #2e2a27);
      }

      .des {
        font-size: 24rpx;
        color: var(--v2-text-muted, #786f66);
      }

      .more-btn {
        font-size: 24rpx;
        color: var(--ui-BG-Main);
      }
    }
  }

  :deep() {
    image {
      display: block;
    }
  }
</style>
