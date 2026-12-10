<template>
  <view class="v2-state-wrap" :class="{ 'v2-state-full': fullHeight }">
    <!-- 加载态 -->
    <view v-if="status === 'loading'" class="v2-state-box">
      <view class="v2-spinner" />
      <text class="v2-state-title">{{ title || '正在加载…' }}</text>
      <text v-if="description" class="v2-state-desc">{{ description }}</text>
    </view>

    <!-- 空数据态 -->
    <view v-else-if="status === 'empty'" class="v2-state-box">
      <text class="v2-state-badge">EMPTY</text>
      <text class="v2-state-title v2-heading">{{ title || '暂无相关内容' }}</text>
      <text class="v2-state-desc">{{ description || '换个筛选条件或去逛逛精选酒款吧' }}</text>
      <button v-if="actionText" class="v2-btn-secondary v2-state-btn" @tap="$emit('action')">
        {{ actionText }}
      </button>
    </view>

    <!-- 加载失败态 -->
    <view v-else-if="status === 'error'" class="v2-state-box">
      <text class="v2-state-badge v2-badge-error">ERROR</text>
      <text class="v2-state-title v2-heading">{{ title || '加载失败' }}</text>
      <text class="v2-state-desc">{{ description || '网络似乎开小差了，请稍后重试' }}</text>
      <button class="v2-btn-primary v2-state-btn" @tap="$emit('retry')">
        {{ actionText || '重新加载' }}
      </button>
    </view>

    <!-- 未登录态 -->
    <view v-else-if="status === 'unauth'" class="v2-state-box">
      <text class="v2-state-badge">MEMBER</text>
      <text class="v2-state-title v2-heading">{{ title || '登录后查看完整内容' }}</text>
      <text class="v2-state-desc">{{
        description || '浏览公开商品无需注册，查看个人资产或下单前请先登录'
      }}</text>
      <button class="v2-btn-primary v2-state-btn" @tap="$emit('login')">
        {{ actionText || '立即登录' }}
      </button>
    </view>

    <!-- 无权限态 -->
    <view v-else-if="status === 'forbidden'" class="v2-state-box">
      <text class="v2-state-badge v2-badge-warn">RESTRICTED</text>
      <text class="v2-state-title v2-heading">{{ title || '当前暂无访问权限' }}</text>
      <text class="v2-state-desc">{{
        description || '该内容仅对符合条件的会员或相关订单参与方开放'
      }}</text>
      <button class="v2-btn-secondary v2-state-btn" @tap="$emit('action')">
        {{ actionText || '返回首页' }}
      </button>
    </view>
  </view>
</template>

<script setup>
  /**
   * 通用页面状态组件（Wave 0 冻结契约 · FR-003）
   * 统一覆盖 loading / empty / error / unauth / forbidden 五类可区分反馈态。
   */
  defineProps({
    status: {
      type: String,
      default: 'empty', // loading | empty | error | unauth | forbidden
    },
    title: {
      type: String,
      default: '',
    },
    description: {
      type: String,
      default: '',
    },
    actionText: {
      type: String,
      default: '',
    },
    fullHeight: {
      type: Boolean,
      default: false,
    },
  });

  defineEmits(['retry', 'action', 'login']);
</script>

<style lang="scss" scoped>
  .v2-state-wrap {
    width: 100%;
    padding: 96rpx 48rpx;
    box-sizing: border-box;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: var(--v2-bg-page, #f9f7f5);
  }
  .v2-state-full {
    min-height: 70vh;
  }
  .v2-state-box {
    width: 100%;
    max-width: 560rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  .v2-state-badge {
    font-size: 20rpx;
    letter-spacing: 4rpx;
    color: var(--v2-brand-olive, #70776b);
    padding: 6rpx 20rpx;
    border: 1rpx solid var(--v2-border-strong, #cfc6ba);
    border-radius: 999rpx;
    margin-bottom: 24rpx;
  }
  .v2-badge-error {
    color: var(--v2-status-danger, #a63d3d);
    border-color: var(--v2-status-danger, #a63d3d);
  }
  .v2-badge-warn {
    color: var(--v2-status-warning, #9a6b32);
    border-color: var(--v2-status-warning, #9a6b32);
  }
  .v2-state-title {
    font-size: 32rpx;
    color: var(--v2-text-primary, #332f2c);
    margin-bottom: 14rpx;
  }
  .v2-state-desc {
    font-size: 26rpx;
    line-height: 1.6;
    color: var(--v2-text-secondary, #6e6761);
    margin-bottom: 36rpx;
  }
  .v2-state-btn {
    min-width: 260rpx;
  }
  .v2-spinner {
    width: 48rpx;
    height: 48rpx;
    border-radius: 50%;
    border: 4rpx solid var(--v2-border-subtle, #e7e1d8);
    border-top-color: var(--v2-brand-olive, #70776b);
    margin-bottom: 24rpx;
  }
</style>
