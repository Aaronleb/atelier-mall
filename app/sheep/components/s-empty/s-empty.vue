<template>
  <view
    class="ss-flex-col ss-col-center ss-row-center empty-box"
    :style="[{ paddingTop: paddingTop + 'rpx' }]"
  >
    <view class="empty-visual"><image class="empty-icon" :src="icon" mode="widthFix"></image></view>
    <view class="empty-text ss-m-t-28 ss-m-b-40">
      <text v-if="text !== ''">{{ text }}</text>
    </view>
    <button class="ss-reset-button empty-btn" v-if="showAction" @tap="clickAction">
      {{ actionText }}
    </button>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  /**
   * 容器组件 - 装修组件的样式容器
   */

  const props = defineProps({
    // 图标
    icon: {
      type: String,
      default: '',
    },
    // 描述
    text: {
      type: String,
      default: '',
    },
    // 是否显示button
    showAction: {
      type: Boolean,
      default: false,
    },
    // button 文字
    actionText: {
      type: String,
      default: '',
    },
    // 链接
    actionUrl: {
      type: String,
      default: '',
    },
    // 间距
    paddingTop: {
      type: String,
      default: '260',
    },
    //主题色
    buttonColor: {
      type: String,
      default: 'var(--v2-brand-forest)',
    },
  });

  const emits = defineEmits(['clickAction']);

  function clickAction() {
    if (props.actionUrl !== '') {
      sheep.$router.go(props.actionUrl);
    }
    emits('clickAction');
  }
</script>

<style lang="scss" scoped>
  .empty-box {
    width: 100%;
    padding-right: 48rpx;
    padding-left: 48rpx;
    box-sizing: border-box;
  }

  .empty-visual {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 280rpx;
    min-height: 240rpx;
    border-radius: 50%;
    background: var(--v2-bg-olive-tint);
  }

  .empty-icon {
    width: 220rpx;
  }

  .empty-text {
    max-width: 560rpx;
    font-size: 27rpx;
    line-height: 1.6;
    font-weight: 400;
    text-align: center;
    color: var(--v2-text-secondary, #605a54);
  }

  .empty-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 280rpx;
    min-height: var(--v2-touch-min);
    border: 0;
    border-radius: 14rpx;
    background: v-bind('buttonColor');
    font-weight: 500;
    color: var(--v2-text-on-dark);
    font-size: 27rpx;
    letter-spacing: 2rpx;
  }
</style>
