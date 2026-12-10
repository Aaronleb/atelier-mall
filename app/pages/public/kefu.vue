<template>
  <s-layout title="联系客服">
    <view class="kefu-page">
      <view class="hero">
        <view class="hero-title">品牌专属客服</view>
        <view class="hero-sub">添加企业微信，获取选酒建议与专属礼遇</view>
      </view>
      <view v-if="state.qrcode" class="qr-card">
        <image :src="state.qrcode" class="qr-img" mode="widthFix" />
        <view class="qr-tip">长按识别二维码添加专属客服</view>
      </view>
      <view v-else class="qr-empty">
        <view class="qr-empty-title">客服二维码待配置</view>
        <view class="qr-empty-sub">可在后台「商城配置」上传客服企微二维码</view>
      </view>
      <view class="actions">
        <button class="action-btn" @tap="copyText">复制客服微信号</button>
        <button class="action-btn ghost" open-type="contact">小程序客服会话</button>
      </view>
      <view class="notes">
        <view class="note-title">服务时间</view>
        <view class="note-item">工作日 10:00–19:00，节假日可留言</view>
        <view class="note-title mt">服务范围</view>
        <view class="note-item">选品推荐 / 礼赠方案 / 订单售后 / 企业采购</view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import ShopConfigApi from '@/sheep/api/trade/shopConfig';

  const state = reactive({ qrcode: '', wechat: '' });

  onShow(async () => {
    const res = await ShopConfigApi.getConfig();
    if (res.code === 0 && res.data) {
      state.qrcode = res.data.kefuQrcode || '';
      state.wechat = res.data.kefuWechat || 'atelier-service';
    }
  });

  function copyText() {
    uni.setClipboardData({
      data: state.wechat || 'atelier-service',
      success: () => uni.showToast({ title: '客服微信已复制', icon: 'none' }),
    });
  }
</script>

<style lang="scss" scoped>
  .kefu-page {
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

    .hero-title {
      font-size: 36rpx;
      font-weight: 600;
    }

    .hero-sub {
      margin-top: 12rpx;
      font-size: 24rpx;
      color: rgba(247, 244, 238, 0.72);
    }
  }

  .qr-card {
    margin-top: 24rpx;
    padding: 36rpx;
    background: #fff;
    border-radius: 20rpx;
    display: flex;
    flex-direction: column;
    align-items: center;

    .qr-img {
      width: 420rpx;
      height: 420rpx;
      background: #f2f2f2;
      border-radius: 12rpx;
    }

    .qr-tip {
      margin-top: 20rpx;
      font-size: 24rpx;
      color: #8a7b52;
    }
  }

  .qr-empty {
    margin-top: 24rpx;
    padding: 60rpx 32rpx;
    background: #fff;
    border-radius: 20rpx;
    text-align: center;

    .qr-empty-title {
      font-size: 30rpx;
      font-weight: 600;
      color: #16312b;
    }

    .qr-empty-sub {
      margin-top: 10rpx;
      font-size: 24rpx;
      color: var(--v2-text-muted, #786f66);
    }
  }

  .actions {
    margin-top: 24rpx;
    display: flex;

    .action-btn {
      flex: 1;
      height: 84rpx;
      line-height: 84rpx;
      border-radius: 42rpx;
      background: #16312b;
      color: #f7f4ee;
      font-size: 28rpx;

      &.ghost {
        margin-left: 20rpx;
        background: transparent;
        border: 1rpx solid #16312b;
        color: #16312b;
      }
    }
  }

  .notes {
    margin-top: 30rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;

    .note-title {
      font-size: 26rpx;
      font-weight: 600;
      color: #16312b;

      &.mt {
        margin-top: 20rpx;
      }
    }

    .note-item {
      margin-top: 8rpx;
      font-size: 24rpx;
      color: var(--v2-text-secondary, #605a54);
    }
  }
</style>
