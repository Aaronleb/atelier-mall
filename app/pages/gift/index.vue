<!-- 礼赠中心 -->
<template>
  <s-layout :bgStyle="{ color: '#f7f4ee' }" title="礼赠臻选">
    <view class="gift-page">
      <image class="hero" :src="'/static/demo/banner3.png'" mode="widthFix" />

      <view class="section">
        <view class="section-head">
          <text class="section-title">礼品卡</text>
          <text class="section-sub">可自定义祝福 · 微信分享送达</text>
        </view>
        <view class="card-list">
          <view class="gift-card" v-for="item in cards" :key="item.id" @tap="send(item)">
            <view class="card-top">
              <text class="card-value">¥{{ item.value }}</text>
              <text class="card-tag">{{ item.tag }}</text>
            </view>
            <view class="card-body">
              <text class="card-name">{{ item.name }}</text>
              <text class="card-desc">{{ item.desc }}</text>
            </view>
            <view class="card-btn">送给好友</view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-head">
          <text class="section-title">礼赠流程</text>
        </view>
        <view class="steps">
          <view class="step" v-for="(s, i) in steps" :key="i">
            <view class="step-num">{{ i + 1 }}</view>
            <text class="step-text">{{ s }}</text>
          </view>
        </view>
      </view>

      <view class="tips">
        <text>· 礼品卡有效期 3 年，可转赠一次</text>
        <text>· 不可提现、不找零，退款原路退回</text>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import sheep from '@/sheep';

  const cards = [
    { id: 1, value: 200, tag: '入门之选', name: '心意卡', desc: '适合日常表达心意' },
    { id: 2, value: 500, tag: '人气之选', name: '臻享卡', desc: '节日送礼首选' },
    { id: 3, value: 1000, tag: '尊享之选', name: '黑金卡', desc: '重要时刻的仪式感' },
  ];
  const steps = ['选择礼品卡', '填写祝福语', '分享给好友', '好友领取使用'];

  function send(item) {
    uni.showToast({ title: '礼品卡功能开发中', icon: 'none' });
  }
</script>

<style lang="scss" scoped>
  .gift-page { padding: 0 0 40rpx; }
  .hero { width: 100%; display: block; }
  .section { padding: 32rpx 32rpx 0; }
  .section-head { display: flex; align-items: baseline; margin-bottom: 20rpx; }
  .section-title { font-size: 32rpx; color: #16312b; font-weight: 600; }
  .section-sub { font-size: 20rpx; color: #a8a094; margin-left: 14rpx; }
  .card-list { display: flex; justify-content: space-between; }
  .gift-card {
    width: 31.5%;
    background: #ffffff;
    border: 1rpx solid rgba(22, 49, 43, 0.08);
    border-radius: 16rpx;
    padding: 20rpx 16rpx 16rpx;
  }
  .card-top { display: flex; flex-direction: column; }
  .card-value { font-size: 40rpx; color: #16312b; font-weight: 600; }
  .card-tag { font-size: 18rpx; color: #c9a227; margin-top: 4rpx; }
  .card-body { margin: 14rpx 0 16rpx; }
  .card-name { display: block; font-size: 24rpx; color: #333; }
  .card-desc { display: block; font-size: 18rpx; color: #a8a094; margin-top: 4rpx; }
  .card-btn {
    text-align: center;
    font-size: 20rpx;
    color: #f7f4ee;
    background: #16312b;
    border-radius: 22rpx;
    padding: 8rpx 0;
  }
  .steps { display: flex; }
  .step { flex: 1; display: flex; flex-direction: column; align-items: center; }
  .step-num {
    width: 44rpx;
    height: 44rpx;
    border-radius: 50%;
    background: rgba(22, 49, 43, 0.08);
    color: #16312b;
    font-size: 22rpx;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .step-text { margin-top: 10rpx; font-size: 20rpx; color: #6b6355; }
  .tips {
    margin: 40rpx 32rpx 0;
    display: flex;
    flex-direction: column;
    font-size: 20rpx;
    color: #a8a094;
    line-height: 1.9;
  }
</style>
