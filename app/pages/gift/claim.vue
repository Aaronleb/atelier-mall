<template>
  <s-layout title="领取礼物">
    <view class="claim-page">
      <view v-if="state.loading" class="state-text">礼物加载中...</view>
      <view v-else-if="state.error" class="state-text">{{ state.error }}</view>
      <view v-else>
        <view class="gift-card">
          <image class="gift-img" :src="state.info.picUrl" mode="aspectFill" />
          <view class="gift-info">
            <view class="ss-font-30 font-bold">{{ state.info.spuName }}</view>
            <view class="ss-font-24 text-gray ss-m-t-6">数量 × {{ state.info.count }}</view>
            <view class="blessing">“{{ state.info.giftMessage || '一份心意，请查收' }}”</view>
            <view class="ss-font-24 text-gray">来自 {{ state.info.buyerName }}</view>
          </view>
        </view>

        <view v-if="state.info.status === 0" class="form-card">
          <view class="ss-font-28 font-bold ss-m-b-16">填写收货地址</view>
          <input v-model="state.form.receiverName" class="input" placeholder="收货人姓名" />
          <input
            v-model="state.form.receiverMobile"
            class="input"
            type="number"
            maxlength="11"
            placeholder="收货人手机号"
          />
          <view class="input region" @tap="state.showRegion = true">
            {{ state.form.areaName || '请选择所在地区' }}
          </view>
          <input
            v-model="state.form.receiverDetailAddress"
            class="input"
            placeholder="详细地址（街道、门牌号）"
          />
          <button class="submit-btn" :disabled="state.submitting" @tap="onSubmit">
            {{ state.submitting ? '提交中...' : '确认领取' }}
          </button>
          <view class="ss-font-22 text-gray ss-m-t-12">
            领取后由品牌方安排发货，物流信息可联系客服查询。
          </view>
        </view>

        <view v-else class="done-card">
          <view class="ss-font-30 font-bold">礼物已领取</view>
          <view class="ss-font-26 text-gray ss-m-t-8">收货人：{{ state.info.receiverName }}</view>
          <view class="ss-font-24 text-gray ss-m-t-4">品牌方将尽快为您安排发货</view>
          <button class="ghost-btn" @tap="goMall">逛逛品牌商城</button>
        </view>
      </view>

      <su-region-picker
        :show="state.showRegion"
        @cancel="state.showRegion = false"
        @confirm="onRegionConfirm"
      />
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import GiftApi from '@/sheep/api/trade/gift';
  import AreaApi from '@/sheep/api/system/area';

  const state = reactive({
    loading: true,
    submitting: false,
    error: '',
    token: '',
    info: {},
    showRegion: false,
    form: {
      receiverName: '',
      receiverMobile: '',
      areaName: '',
      receiverAreaId: 0,
      receiverDetailAddress: '',
    },
  });

  onLoad(async (options) => {
    state.token = options?.token || '';
    if (!state.token) {
      state.loading = false;
      state.error = '礼赠链接不完整';
      return;
    }
    await getGiftInfo();
    getAreaData();
  });

  async function getGiftInfo() {
    state.loading = true;
    const res = await GiftApi.getGiftInfo(state.token);
    state.loading = false;
    if (res.code === 0) {
      state.info = res.data || {};
      if (state.info.status === 0 && !state.form.receiverName) {
        state.form.receiverName = '';
      }
    } else {
      state.error = res.msg || '礼物不存在或链接已失效';
    }
  }

  function getAreaData() {
    if (!uni.getStorageSync('areaData')) {
      AreaApi.getAreaTree().then((res) => {
        if (res.code === 0) {
          uni.setStorageSync('areaData', res.data);
        }
      });
    }
  }

  function onRegionConfirm(e) {
    state.form.areaName = `${e.province_name} ${e.city_name} ${e.district_name}`;
    state.form.receiverAreaId = e.district_id || e.city_id || e.province_id;
    state.showRegion = false;
  }

  async function onSubmit() {
    if (!state.form.receiverName.trim()) {
      sheep.$helper.toast('请填写收货人姓名');
      return;
    }
    if (!/^1(3|4|5|6|7|8|9)\d{9}$/.test(state.form.receiverMobile)) {
      sheep.$helper.toast('请填写正确的手机号');
      return;
    }
    if (!state.form.receiverAreaId) {
      sheep.$helper.toast('请选择所在地区');
      return;
    }
    if (!state.form.receiverDetailAddress.trim()) {
      sheep.$helper.toast('请填写详细地址');
      return;
    }
    state.submitting = true;
    const res = await GiftApi.claimGift({
      token: state.token,
      receiverName: state.form.receiverName.trim(),
      receiverMobile: state.form.receiverMobile,
      receiverAreaId: state.form.receiverAreaId,
      receiverDetailAddress: state.form.receiverDetailAddress.trim(),
    });
    state.submitting = false;
    if (res.code === 0) {
      sheep.$helper.toast('领取成功，礼物将尽快发出');
      await getGiftInfo();
    } else {
      sheep.$helper.toast(res.msg || '领取失败，请稍后重试');
    }
  }

  function goMall() {
    sheep.$router.go('/pages/index/index', {}, { redirect: true });
  }
</script>

<style lang="scss" scoped>
  .claim-page {
    min-height: 100vh;
    padding: 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .state-text {
    padding: 120rpx 0;
    text-align: center;
    color: #888;
    font-size: 28rpx;
  }

  .gift-card {
    display: flex;
    padding: 24rpx;
    background: #16312b;
    border-radius: 20rpx;
    color: #f7f4ee;

    .gift-img {
      width: 180rpx;
      height: 180rpx;
      border-radius: 12rpx;
      flex: none;
    }

    .gift-info {
      margin-left: 24rpx;
      flex: 1;
    }

    .blessing {
      margin: 16rpx 0 8rpx;
      font-size: 28rpx;
      color: #c9a227;
      line-height: 1.5;
    }
  }

  .form-card,
  .done-card {
    margin-top: 24rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;
  }

  .input {
    height: 88rpx;
    line-height: 88rpx;
    padding: 0 20rpx;
    margin-bottom: 20rpx;
    background: #f7f7f7;
    border-radius: 12rpx;
    font-size: 28rpx;
  }

  .submit-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 12rpx;
    border-radius: 44rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 30rpx;
  }

  .ghost-btn {
    height: 80rpx;
    line-height: 80rpx;
    margin-top: 28rpx;
    border-radius: 40rpx;
    background: #f1ede4;
    color: #16312b;
    font-size: 28rpx;
  }
</style>
