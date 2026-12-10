<!-- 分销：商菜单栏 -->
<template>
  <view class="menu-box ss-flex-col">
    <view class="section-heading">
      <text class="title">推广工具</text>
      <text class="subtitle">单层推广 · 佣金独立核算</text>
    </view>
    <view class="menu-list ss-flex ss-flex-wrap">
      <button
        v-for="item in state.menuList"
        :key="item.title"
        class="item-box ss-reset-button ss-flex-col ss-col-center"
        @tap="sheep.$router.go(item.path)"
      >
        <view class="menu-icon ss-m-b-10">{{ item.short }}</view>
        <view class="menu-title">{{ item.title }}</view>
      </button>
    </view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { reactive } from 'vue';

  const state = reactive({
    menuList: [
      {
        short: '佣',
        title: '佣金明细',
        path: '/pages/commission/wallet',
      },
      {
        short: '单',
        title: '推广订单',
        path: '/pages/commission/order',
      },
      {
        short: '品',
        title: '推广商品',
        path: '/pages/commission/goods',
      },
      {
        short: '享',
        title: '邀请海报',
        path: 'action:showShareModal',
      },
    ],
  });
</script>

<style lang="scss" scoped>
  .menu-box {
    margin: 28rpx auto;
    width: 694rpx;
    z-index: 3;
    position: relative;
  }

  .section-heading {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    margin-bottom: 20rpx;
  }

  .title {
    font-family: 'Songti SC', 'STSong', serif;
    font-size: 32rpx;
    font-weight: 600;
    color: #332f2c;
  }

  .subtitle {
    font-size: 22rpx;
    color: #706963;
  }

  .menu-list {
    padding: 32rpx 0 12rpx;
    background: #ffffff;
    border: 1rpx solid #e7e1d8;
    border-radius: 20rpx;
  }

  .item-box {
    width: 25%;
    min-height: 144rpx;
    margin-bottom: 20rpx;
    background: transparent;
    color: #4d4844;
    line-height: 1.4;
  }

  .menu-icon {
    width: 72rpx;
    height: 72rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #eef0ec;
    border: 1rpx solid #d8cfc4;
    border-radius: 22rpx;
    color: #545a50;
    font-family: 'Songti SC', 'STSong', serif;
    font-size: 30rpx;
    font-weight: 600;
  }

  .menu-title {
    font-size: 24rpx;
    font-weight: 500;
  }
</style>
