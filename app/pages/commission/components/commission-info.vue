<!-- 分销商信息  -->
<template>
  <view class="user-card ss-flex ss-col-bottom">
    <view class="card-top ss-flex ss-row-between">
      <view class="ss-flex">
        <view class="head-img-box">
          <image
            v-if="userInfo.avatar"
            class="head-img"
            :src="sheep.$url.cdn(userInfo.avatar)"
            mode="aspectFill"
          />
          <view v-else class="head-img head-img-fallback">
            {{ userInfo.nickname?.slice(0, 1) || '团' }}
          </view>
        </view>
        <view class="ss-flex-col">
          <view class="user-name">{{ userInfo.nickname }}</view>
          <view class="user-role">杯间酒里 · 认证团长</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { computed } from 'vue';

  const userInfo = computed(() => sheep.$store('user').userInfo);
</script>

<style lang="scss" scoped>
  .user-card {
    width: 700rpx;
    min-height: 220rpx;
    margin: -64rpx auto 24rpx;
    padding: 104rpx 32rpx 32rpx;
    box-sizing: border-box;
    background: linear-gradient(135deg, #70776b, #545a50);
    border: 1rpx solid #8d9488;
    border-radius: 24rpx;
  }

  .head-img-box {
    margin-right: 20rpx;
    width: 100rpx;
    height: 100rpx;
    border-radius: 50%;
    position: relative;
    background: #f9f7f5;
  }

  .head-img {
    width: 92rpx;
    height: 92rpx;
    border-radius: 50%;
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
  }

  .head-img-fallback {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #eef0ec;
    color: #545a50;
    font-size: 36rpx;
    font-weight: 600;
  }

  .card-top {
    box-sizing: border-box;
  }

  .user-name {
    font-size: 32rpx;
    font-weight: 600;
    color: #ffffff;
    line-height: 40rpx;
  }

  .user-role {
    margin-top: 12rpx;
    color: rgba(255, 255, 255, 0.82);
    font-size: 22rpx;
  }
</style>
