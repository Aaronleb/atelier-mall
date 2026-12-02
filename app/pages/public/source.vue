<template>
  <s-layout title="来源已记录">
    <view class="source-page">
      <view class="card">
        <view class="ss-font-34 font-bold">{{ state.title }}</view>
        <view class="ss-font-26 text-gray ss-m-t-12">{{ state.subtitle }}</view>
        <view v-if="state.source" class="source-box">
          <view class="source-name">{{ state.source.name }}</view>
          <view class="ss-font-24 text-gray ss-m-t-6">{{ typeText(state.source.type) }}</view>
        </view>
        <button class="go-btn" @tap="goMall">逛逛品牌商城</button>
        <view class="ss-font-22 text-gray ss-m-t-16">
          你的来源只用于品牌服务与活动统计，不会对外公开。
        </view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad, onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import SourceApi from '@/sheep/api/member/source';

  const state = reactive({
    code: '',
    source: null,
    title: '正在记录来源...',
    subtitle: '首次来源会保存到你的会员档案',
    pending: false,
  });

  const typeMap = {
    1: '个人微信分享',
    2: '线下活动',
    3: '企微老客',
    4: '礼赠收礼',
    5: '团长/合作渠道',
    6: '自然流量',
    7: '其他',
  };
  function typeText(type) {
    return typeMap[type] || '品牌渠道';
  }

  onLoad((options) => {
    state.code = options?.code || '';
    if (state.code) {
      uni.setStorageSync('pendingSourceCode', state.code);
    }
  });

  onShow(async () => {
    if (!state.code) {
      state.title = '来源参数缺失';
      state.subtitle = '请通过品牌分享的专属入口进入';
      return;
    }
    if (!sheep.$store('user').isLogin) {
      state.title = '请先登录';
      state.subtitle = '登录后将自动记录首次来源';
      state.pending = true;
      return;
    }
    const res = await SourceApi.report(state.code);
    if (res.code === 0) {
      state.source = res.data;
      state.title = '来源已记录';
      state.subtitle = '感谢你参与品牌活动';
      uni.removeStorageSync('pendingSourceCode');
    } else {
      state.title = '来源记录失败';
      state.subtitle = res.msg || '请稍后再试';
    }
  });

  function goMall() {
    sheep.$router.go('/pages/index/index', {}, { redirect: true });
  }
</script>

<style lang="scss" scoped>
  .source-page {
    min-height: 100vh;
    padding: 40rpx 28rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .card {
    padding: 48rpx 36rpx;
    border-radius: 24rpx;
    background: #16312b;
    color: #f7f4ee;
    text-align: center;
  }

  .source-box {
    margin: 36rpx 0;
    padding: 28rpx;
    border-radius: 16rpx;
    background: rgba(255, 255, 255, 0.08);

    .source-name {
      font-size: 32rpx;
      color: #c9a227;
    }
  }

  .go-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 24rpx;
    border-radius: 44rpx;
    background: #c9a227;
    color: #16312b;
    font-size: 30rpx;
    font-weight: 600;
  }
</style>
