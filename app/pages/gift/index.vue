<!-- 礼赠中心（V2 · FR-060 ~ FR-063） -->
<template>
  <view class="v2-page gift-apple-page">
    <s-layout
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
      title="杯间礼赠"
    >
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
  </view>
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

  /* Apple-inspired gifting skin; navigation and gift rules are unchanged. */
  .gift-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #6e6e73;
    --v2-text-faint: #86868b;
    --v2-text-on-dark: #ffffff;
    --v2-brand-forest: #263b32;
    --v2-brand-olive: #263b32;
    --v2-brand-olive-dark: #263b32;
    --v2-brand-brass: #86868b;
    --v2-border-subtle: rgba(0, 0, 0, 0.06);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .gift-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .gift-page {
    padding: 24rpx 28rpx 48rpx;
    background: #f5f5f7;
  }

  .hero-card {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    padding: 44rpx 32rpx 32rpx;
    border: 0;
    border-radius: 32rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);

    .hero-badge {
      margin-bottom: 16rpx;
      color: #86868b;
      font-size: 20rpx;
      font-weight: 500;
      letter-spacing: 3rpx;
    }

    .hero-title {
      margin-bottom: 18rpx;
      color: #1d1d1f;
      font-family: var(--v2-font-sans);
      font-size: 44rpx;
      font-weight: 600;
      letter-spacing: 0;
      line-height: 1.25;
    }

    .hero-desc {
      margin-bottom: 30rpx;
      color: #6e6e73;
      font-size: 25rpx;
      line-height: 1.65;
    }

    .hero-btn {
      width: 100%;
      border: 0;
      border-radius: 999rpx;
      background: #263b32;
      box-shadow: 0 8rpx 20rpx rgba(38, 59, 50, 0.16);
      color: #ffffff;
      font-weight: 600;
      letter-spacing: 0;

      &::after {
        border: 0;
      }
    }
  }

  .adult-banner {
    display: flex;
    align-items: flex-start;
    gap: 14rpx;
    margin-top: 18rpx;
    padding: 20rpx 22rpx;
    border: 0;
    border-radius: 20rpx;
    background: #ececef;

    .adult-tag {
      flex: none;
      padding: 4rpx 14rpx;
      border: 0;
      border-radius: 999rpx;
      background: #ffffff;
      color: #6e6e73;
      font-size: 20rpx;
      line-height: 1.4;
    }

    .adult-text {
      color: #6e6e73;
      font-size: 23rpx;
      line-height: 1.55;
    }
  }

  .section {
    margin-top: 36rpx;
  }

  .section-head {
    display: flex;
    align-items: baseline;
    margin-bottom: 20rpx;
  }

  .section-title {
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-size: 32rpx;
    font-weight: 600;
    letter-spacing: 0;
  }

  .section-sub {
    margin-left: 14rpx;
    color: #86868b;
    font-size: 21rpx;
  }

  .steps {
    display: flex;
    padding: 32rpx 12rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .step {
    display: flex;
    flex: 1;
    flex-direction: column;
    align-items: center;
    min-width: 0;
  }

  .step-num {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52rpx;
    height: 52rpx;
    border-radius: 50%;
    background: #f5f5f7;
    color: #263b32;
    font-family: var(--v2-font-num);
    font-size: 24rpx;
    font-weight: 600;
  }

  .step-text {
    margin-top: 14rpx;
    color: #1d1d1f;
    font-size: 21rpx;
    line-height: 1.45;
    text-align: center;
  }

  .rule-card {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
    padding: 28rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .rule-item {
    color: #6e6e73;
    font-size: 24rpx;
    line-height: 1.65;
  }

  @media (max-width: 340px) {
    .gift-page {
      padding-right: 20rpx;
      padding-left: 20rpx;
    }

    .hero-card {
      padding: 36rpx 26rpx 28rpx;
    }

    .hero-title {
      font-size: 40rpx;
    }

    .section-sub {
      display: none;
    }

    .steps {
      padding-right: 8rpx;
      padding-left: 8rpx;
    }

    .step-text {
      font-size: 20rpx;
    }
  }
</style>
