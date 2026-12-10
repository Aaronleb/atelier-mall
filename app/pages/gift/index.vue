<!-- 礼赠中心（V2 · FR-060 ~ FR-063） -->
<template>
  <s-layout :bgStyle="{ color: '#f9f7f5' }" title="杯间礼赠">
    <view class="v2-page gift-page">
      <view class="hero-card">
        <text class="hero-badge">ATELIER GIFTING</text>
        <text class="hero-title v2-heading">以酒寄意，礼赠好友</text>
        <text class="hero-desc">
          挑选品牌直营佳酿并完成支付，生成单笔专属分享卡片；好友自行填写收货地址，双方隐私严格隔离。
        </text>
        <button class="v2-btn-primary hero-btn" @tap="goCategory">挑选可礼赠酒款</button>
      </view>

      <view class="adult-banner">
        <text class="adult-tag">合规提示</text>
        <text class="adult-text"
          >酒类商品仅向年满 18 周岁的成年人销售与礼赠，未成年人禁止购买或领取。</text
        >
      </view>

      <view class="section">
        <view class="section-head">
          <text class="section-title v2-heading">礼赠流程</text>
          <text class="section-sub">支付后分享 · 双方视角透明</text>
        </view>
        <view class="steps">
          <view class="step" v-for="(s, i) in steps" :key="i">
            <view class="step-num">{{ i + 1 }}</view>
            <text class="step-text">{{ s }}</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-head">
          <text class="section-title v2-heading">礼赠保障规则</text>
        </view>
        <view class="rule-card">
          <text class="rule-item">· 仅支付成功的礼赠订单可分享领取，单笔链接唯一绑定。</text>
          <text class="rule-item">· 收礼人看不到您的其他订单、余额、积分与无关账户信息。</text>
          <text class="rule-item">· 超过领取有效期仍未领取的礼物，系统自动取消并原路退款。</text>
          <text class="rule-item"
            >· 每一笔礼物都有独立进度，送礼人与收礼人只会看到与自己相关的信息。</text
          >
        </view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import sheep from '@/sheep';

  const steps = ['选择佳酿下单', '完成支付留祝福', '微信分享好友', '好友填址直发'];

  function goCategory() {
    sheep.$router.go('/pages/index/category');
  }
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  .gift-page {
    padding: var(--v2-space-md);
  }

  .hero-card {
    padding: 40rpx var(--v2-space-md);
    border-radius: var(--v2-radius-lg);
    background: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    display: flex;
    flex-direction: column;
    align-items: flex-start;

    .hero-badge {
      font-size: 20rpx;
      letter-spacing: 3rpx;
      color: var(--v2-brand-olive);
      margin-bottom: 12rpx;
    }

    .hero-title {
      font-size: 40rpx;
      font-weight: 600;
      margin-bottom: 16rpx;
    }

    .hero-desc {
      font-size: 26rpx;
      line-height: 1.6;
      color: var(--v2-text-secondary);
      margin-bottom: 28rpx;
    }

    .hero-btn {
      width: 100%;
    }
  }

  .adult-banner {
    margin-top: var(--v2-space-sm);
    padding: 18rpx 22rpx;
    border-radius: var(--v2-radius-md);
    background: var(--v2-bg-subtle);
    display: flex;
    align-items: flex-start;
    gap: 12rpx;

    .adult-tag {
      flex: none;
      font-size: 20rpx;
      color: var(--v2-status-warning);
      border: 1rpx solid var(--v2-status-warning);
      border-radius: var(--v2-radius-pill);
      padding: 2rpx 12rpx;
    }

    .adult-text {
      font-size: 24rpx;
      line-height: 1.5;
      color: var(--v2-text-secondary);
    }
  }

  .section {
    margin-top: var(--v2-space-lg);
  }

  .section-head {
    display: flex;
    align-items: baseline;
    margin-bottom: 20rpx;
  }

  .section-title {
    font-size: 32rpx;
    font-weight: 600;
  }

  .section-sub {
    font-size: 22rpx;
    color: var(--v2-text-muted);
    margin-left: 14rpx;
  }

  .steps {
    display: flex;
    padding: 28rpx 16rpx;
    background: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-lg);
  }

  .step {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .step-num {
    width: 48rpx;
    height: 48rpx;
    border-radius: 50%;
    background: var(--v2-bg-olive-tint);
    color: var(--v2-brand-olive-dark);
    font-size: 24rpx;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .step-text {
    margin-top: 12rpx;
    font-size: 22rpx;
    color: var(--v2-text-body);
    text-align: center;
  }

  .rule-card {
    padding: 24rpx;
    background: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-lg);
    display: flex;
    flex-direction: column;
    gap: 12rpx;
  }

  .rule-item {
    font-size: 24rpx;
    line-height: 1.6;
    color: var(--v2-text-secondary);
  }
</style>
