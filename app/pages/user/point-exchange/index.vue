<template>
  <s-layout title="积分兑券">
    <view class="px-page">
      <view class="hero">
        <view class="hero-label">我的积分</view>
        <view class="hero-point">{{ state.point }}</view>
        <view class="hero-sub">积分可兑换专属优惠券</view>
      </view>

      <view v-if="state.loading" class="state-text">加载中...</view>
      <view v-else-if="state.rules.length === 0" class="state-text">暂无可兑换的优惠券</view>

      <view v-for="rule in state.rules" :key="rule.id" class="rule-card">
        <view class="rule-main">
          <view class="rule-name">{{ rule.couponName }}</view>
          <view class="rule-desc">每人限兑 {{ rule.perUserLimit }} 次 · 已兑 {{ rule.exchangedCount }} 次</view>
        </view>
        <view class="rule-side">
          <view class="rule-cost">{{ rule.pointCost }} 积分</view>
          <button class="rule-btn" :disabled="!rule.canExchange" @tap="onExchange(rule)">
            {{ rule.exchangedCount >= rule.perUserLimit ? '已兑完' : rule.canExchange ? '立即兑换' : '积分不足' }}
          </button>
        </view>
      </view>

      <view class="notes">兑换成功后优惠券将自动发放到「我的优惠券」，可在下单时使用。</view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import PointExchangeApi from '@/sheep/api/promotion/pointExchange';
  import UserApi from '@/sheep/api/member/user';

  const state = reactive({ loading: true, rules: [], point: 0 });

  onShow(async () => {
    await load();
  });

  async function load() {
    state.loading = true;
    try {
      const [listRes, userRes] = await Promise.all([PointExchangeApi.getList(), UserApi.getUserInfo()]);
      if (listRes.code === 0) {
        state.rules = listRes.data || [];
      }
      if (userRes.code === 0 && userRes.data) {
        state.point = Number(userRes.data.point || 0);
      }
    } finally {
      state.loading = false;
    }
  }

  async function onExchange(rule) {
    if (!rule.canExchange) {
      return;
    }
    const res = await PointExchangeApi.exchange(rule.id);
    if (res.code === 0) {
      sheep.$helper.toast('兑换成功，优惠券已到账');
      await load();
    } else {
      sheep.$helper.toast(res.msg || '兑换失败');
    }
  }
</script>

<style lang="scss" scoped>
  .px-page {
    min-height: 100vh;
    padding: 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .hero {
    padding: 36rpx 32rpx;
    border-radius: 20rpx;
    background: linear-gradient(135deg, #16312b, #2c4a3f);
    color: #f7f4ee;

    .hero-label {
      font-size: 24rpx;
      color: rgba(247, 244, 238, 0.72);
    }

    .hero-point {
      margin-top: 8rpx;
      font-size: 56rpx;
      font-weight: 600;
      color: #c9a227;
    }

    .hero-sub {
      margin-top: 6rpx;
      font-size: 24rpx;
      color: rgba(247, 244, 238, 0.72);
    }
  }

  .state-text {
    padding: 80rpx 0;
    text-align: center;
    color: var(--v2-text-muted, #786f66);
    font-size: 26rpx;
  }

  .rule-card {
    display: flex;
    align-items: center;
    margin-top: 20rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;

    .rule-main {
      flex: 1;

      .rule-name {
        font-size: 30rpx;
        font-weight: 600;
        color: #16312b;
      }

      .rule-desc {
        margin-top: 8rpx;
        font-size: 22rpx;
        color: var(--v2-text-muted, #786f66);
      }
    }

    .rule-side {
      text-align: right;

      .rule-cost {
        font-size: 26rpx;
        color: #c9a227;
        font-weight: 600;
      }

      .rule-btn {
        height: 60rpx;
        line-height: 60rpx;
        margin-top: 10rpx;
        padding: 0 28rpx;
        border-radius: 30rpx;
        background: #16312b;
        color: #f7f4ee;
        font-size: 24rpx;

        &[disabled] {
          background: #d8d4ca;
          color: #fff;
        }
      }
    }
  }

  .notes {
    margin-top: 24rpx;
    text-align: center;
    font-size: 22rpx;
    color: var(--v2-text-muted, #786f66);
  }
</style>
