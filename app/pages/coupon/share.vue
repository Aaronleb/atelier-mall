<template>
  <s-layout title="好友赠券">
    <view class="share-page">
      <view v-if="state.loading" class="state-text">加载中...</view>
      <view v-else-if="state.error" class="state-text">{{ state.error }}</view>
      <template v-else>
        <view class="coupon-card">
          <view class="coupon-left">
            <view class="coupon-name">{{ state.share.name }}</view>
            <view class="coupon-desc">{{ state.share.description }}</view>
            <view class="coupon-rule">剩余 {{ state.share.remainCount }} / {{ state.share.maxCount }} 张</view>
          </view>
          <view class="coupon-right">
            <view class="coupon-price">
              <text class="unit">¥</text>{{ fenToYuan(state.share.discountPrice) }}
            </view>
            <view class="coupon-cond" v-if="state.share.usePrice > 0">满 {{ fenToYuan(state.share.usePrice) }} 可用</view>
            <view class="coupon-cond" v-else>无门槛</view>
          </view>
        </view>
        <button class="receive-btn" :disabled="state.receiving || state.receivedCount >= 1" @tap="onReceive">
          {{ state.receivedCount >= 1 ? '已领取' : state.receiving ? '领取中...' : '立即领取' }}
        </button>
        <view class="tips">领取后可在「我的优惠券」查看，下单时使用</view>
      </template>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import { getCouponShare, receiveCouponShare } from '@/sheep/api/promotion/coupon';

  const state = reactive({ loading: true, error: '', share: {}, receiving: false, receivedCount: 0 });

  function fenToYuan(fen) {
    return ((Number(fen) || 0) / 100).toFixed(0);
  }

  onLoad(async (query) => {
    const token = query.token;
    if (!token) {
      state.loading = false;
      state.error = '分享链接不完整';
      return;
    }
    state.token = token;
    const res = await getCouponShare(token);
    state.loading = false;
    if (res.code === 0) {
      state.share = res.data || {};
    } else {
      state.error = res.msg || '分享链接已失效';
    }
  });

  async function onReceive() {
    state.receiving = true;
    try {
      const res = await receiveCouponShare(state.token);
      if (res.code === 0) {
        state.receivedCount = 1;
        sheep.$helper.toast('领取成功，已放入我的优惠券');
      } else {
        sheep.$helper.toast(res.msg || '领取失败');
      }
    } finally {
      state.receiving = false;
    }
  }
</script>

<style lang="scss" scoped>
  .share-page {
    min-height: 100vh;
    padding: 32rpx 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .state-text {
    padding: 120rpx 0;
    text-align: center;
    color: var(--v2-text-muted, #786f66);
    font-size: 26rpx;
  }

  .coupon-card {
    display: flex;
    align-items: center;
    padding: 40rpx 32rpx;
    background: linear-gradient(135deg, #16312b, #2c4a3f);
    border-radius: 20rpx;
    color: #f7f4ee;

    .coupon-left {
      flex: 1;

      .coupon-name {
        font-size: 34rpx;
        font-weight: 600;
      }

      .coupon-desc {
        margin-top: 10rpx;
        font-size: 24rpx;
        color: rgba(247, 244, 238, 0.72);
      }

      .coupon-rule {
        margin-top: 16rpx;
        font-size: 22rpx;
        color: #c9a227;
      }
    }

    .coupon-right {
      text-align: right;

      .coupon-price {
        font-size: 56rpx;
        font-weight: 600;
        color: #c9a227;

        .unit {
          font-size: 26rpx;
          margin-right: 4rpx;
        }
      }

      .coupon-cond {
        margin-top: 6rpx;
        font-size: 22rpx;
        color: rgba(247, 244, 238, 0.72);
      }
    }
  }

  .receive-btn {
    margin-top: 40rpx;
    height: 92rpx;
    line-height: 92rpx;
    border-radius: 46rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 32rpx;

    &[disabled] {
      background: #b9b3a4;
    }
  }

  .tips {
    margin-top: 20rpx;
    text-align: center;
    font-size: 22rpx;
    color: var(--v2-text-muted, #786f66);
  }
</style>
