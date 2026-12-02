<template>
  <s-layout title="送给好友">
    <view class="share-page">
      <view class="wish-card">
        <view class="ss-font-32 font-bold">礼物已准备好</view>
        <view class="ss-font-26 text-gray ss-m-t-10">
          把祝福和链接发给好友，Ta 打开后免注册填写地址即可收货。
        </view>
      </view>

      <view class="blessing-box">“{{ state.info.giftMessage || '一份心意，请查收' }}”</view>

      <view class="link-box">{{ state.link }}</view>

      <button class="submit-btn" @tap="onCopy">复制分享链接</button>
      <button class="ghost-btn" @tap="onPreview">预览收礼页面</button>

      <view class="status-box">
        <view v-if="state.info.status === 0" class="ss-font-26">等待好友填写收货地址</view>
        <view v-else class="ss-font-26">好友已填写收货地址，礼物将尽快发出</view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import GiftApi from '@/sheep/api/trade/gift';

  const state = reactive({
    orderId: '',
    info: {},
    link: '',
  });

  onLoad(async (options) => {
    state.orderId = options?.orderId || '';
    if (!state.orderId) {
      return;
    }
    const res = await GiftApi.getGiftShareInfo(state.orderId);
    if (res.code === 0) {
      state.info = res.data || {};
      state.link = buildLink(state.info.token);
    }
  });

  function buildLink(token) {
    if (!token) {
      return '';
    }
    // #ifdef H5
    return `${window.location.origin}/pages/gift/claim?token=${token}`;
    // #endif
    // #ifndef H5
    return `/pages/gift/claim?token=${token}`;
    // #endif
  }

  function onCopy() {
    if (!state.link) {
      sheep.$helper.toast('链接生成中，请稍后');
      return;
    }
    uni.setClipboardData({
      data: state.link,
      success: () => sheep.$helper.toast('已复制，去微信粘贴给好友吧'),
    });
  }

  function onPreview() {
    if (!state.info.token) {
      return;
    }
    sheep.$router.go('/pages/gift/claim', { token: state.info.token });
  }
</script>

<style lang="scss" scoped>
  .share-page {
    min-height: 100vh;
    padding: 28rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .wish-card {
    padding: 32rpx;
    background: #fff;
    border-radius: 20rpx;
  }

  .blessing-box {
    margin-top: 24rpx;
    padding: 36rpx 28rpx;
    border-radius: 20rpx;
    background: #16312b;
    color: #c9a227;
    font-size: 32rpx;
    line-height: 1.6;
  }

  .link-box {
    margin-top: 24rpx;
    padding: 24rpx;
    border-radius: 16rpx;
    background: #fff;
    font-size: 24rpx;
    color: #666;
    word-break: break-all;
  }

  .submit-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 36rpx;
    border-radius: 44rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 30rpx;
  }

  .ghost-btn {
    height: 80rpx;
    line-height: 80rpx;
    margin-top: 20rpx;
    border-radius: 40rpx;
    background: #f1ede4;
    color: #16312b;
    font-size: 28rpx;
  }

  .status-box {
    margin-top: 28rpx;
    text-align: center;
    color: #888;
  }
</style>
