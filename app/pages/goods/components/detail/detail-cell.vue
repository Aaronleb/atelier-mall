<!-- 商品详情：cell 组件 -->
<template>
  <view class="detail-cell-wrap ss-flex ss-col-center ss-row-between" @tap="onClick">
    <view class="label-text">{{ label }}</view>
    <view class="cell-content ss-line-1 ss-flex-1">{{ value }}</view>
    <button class="ss-reset-button">
      <text class="_icon-forward right-forwrad-icon"></text>
    </button>
  </view>
</template>

<script setup>
  /**
   * 详情 cell
   *
   */
  const props = defineProps({
    label: {
      type: String,
      default: '',
    },
    value: {
      type: String,
      default: '',
    },
  });

  const emits = defineEmits(['click']);

  // 点击
  const onClick = () => {
    emits('click');
  };
</script>

<style lang="scss" scoped>
  .detail-cell-wrap {
    min-height: 100rpx;
    padding: 0 24rpx;

    .label-text {
      font-size: 25rpx;
      font-weight: 400;
      color: var(--v2-text-muted, #786f66);
      margin-right: 32rpx;
    }

    .cell-content {
      font-size: 27rpx;
      font-weight: 500;
      color: var(--v2-brand-forest);
    }

    .right-forwrad-icon {
      font-size: 28rpx;
      font-weight: 500;
      color: var(--v2-text-muted, #786f66);
    }
  }
</style>
