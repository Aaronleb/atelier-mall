<template>
  <s-layout title="申请开票">
    <view class="apply-page">
      <view class="form-card">
        <view class="form-title">发票信息</view>

        <view class="form-item">
          <text class="label">发票类型</text>
          <view class="type-switch">
            <view
              class="type-item"
              :class="{ active: state.form.type === 1 }"
              @tap="state.form.type = 1"
            >
              个人
            </view>
            <view
              class="type-item"
              :class="{ active: state.form.type === 2 }"
              @tap="state.form.type = 2"
            >
              企业
            </view>
          </view>
        </view>

        <view class="form-item">
          <text class="label">{{ state.form.type === 2 ? '企业名称' : '发票抬头' }}</text>
          <input v-model="state.form.title" class="input" placeholder="请输入发票抬头" />
        </view>

        <view class="form-item" v-if="state.form.type === 2">
          <text class="label">税号</text>
          <input v-model="state.form.taxNo" class="input" placeholder="请输入企业税号" />
        </view>

        <view class="form-item">
          <text class="label">接收邮箱</text>
          <input v-model="state.form.email" class="input" placeholder="电子发票接收邮箱" />
        </view>

        <view class="form-item">
          <text class="label">联系手机</text>
          <input v-model="state.form.mobile" class="input" type="number" maxlength="11" placeholder="联系手机号" />
        </view>

        <view class="amount-box">
          <text>开票金额</text>
          <text class="amount">￥{{ fen2yuan(state.amount) }}</text>
        </view>
      </view>

      <button class="submit-btn" :disabled="state.submitting" @tap="onSubmit">
        {{ state.submitting ? '提交中...' : '提交申请' }}
      </button>
      <view class="tips">电子发票将在 1-3 个工作日内开具并发送至预留邮箱。</view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import InvoiceApi from '@/sheep/api/trade/invoice';
  import { fen2yuan } from '@/sheep/hooks/useGoods';

  const state = reactive({
    submitting: false,
    orderId: 0,
    amount: 0,
    form: {
      type: 1,
      title: '',
      taxNo: '',
      email: '',
      mobile: '',
    },
  });

  onLoad((options) => {
    state.orderId = Number(options?.orderId || 0);
    state.amount = Number(options?.amount || 0);
    state.form.email = sheep.$store('user').userInfo?.email || '';
    state.form.mobile = sheep.$store('user').userInfo?.mobile || '';
  });

  async function onSubmit() {
    if (!state.orderId) {
      sheep.$helper.toast('订单不存在');
      return;
    }
    if (!state.form.title.trim()) {
      sheep.$helper.toast('请填写发票抬头');
      return;
    }
    if (state.form.type === 2 && !state.form.taxNo.trim()) {
      sheep.$helper.toast('企业发票请填写税号');
      return;
    }
    state.submitting = true;
    const res = await InvoiceApi.createInvoice({
      orderId: state.orderId,
      type: state.form.type,
      title: state.form.title.trim(),
      taxNo: state.form.taxNo.trim(),
      content: '商品明细',
      email: state.form.email.trim(),
      mobile: state.form.mobile,
    });
    state.submitting = false;
    if (res.code === 0) {
      sheep.$helper.toast('申请成功，发票开具后可在“我的-发票”查看');
      setTimeout(() => sheep.$router.go('/pages/user/invoice/list', {}, { redirect: true }), 800);
    } else {
      sheep.$helper.toast(res.msg || '申请失败');
    }
  }
</script>

<style lang="scss" scoped>
  .apply-page {
    min-height: 100vh;
    padding: 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .form-card {
    padding: 8rpx 28rpx 28rpx;
    background: #fff;
    border-radius: 20rpx;
  }

  .form-title {
    padding: 24rpx 0 8rpx;
    font-size: 30rpx;
    font-weight: 600;
  }

  .form-item {
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f2f2f2;
  }

  .label {
    font-size: 26rpx;
    color: var(--v2-text-secondary, #605a54);
  }

  .input {
    margin-top: 16rpx;
    height: 72rpx;
    line-height: 72rpx;
    padding: 0 20rpx;
    background: #f7f7f7;
    border-radius: 12rpx;
    font-size: 28rpx;
  }

  .type-switch {
    display: flex;
    margin-top: 16rpx;
  }

  .type-item {
    margin-right: 20rpx;
    padding: 12rpx 40rpx;
    border-radius: 12rpx;
    background: #f7f7f7;
    font-size: 28rpx;
    color: var(--v2-text-secondary, #605a54);

    &.active {
      background: #16312b;
      color: #f7f4ee;
    }
  }

  .amount-box {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 24rpx;
    font-size: 28rpx;
    color: var(--v2-text-primary, #2e2a27);

    .amount {
      color: #16312b;
      font-weight: 600;
    }
  }

  .submit-btn {
    height: 88rpx;
    line-height: 88rpx;
    margin-top: 32rpx;
    border-radius: 44rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 30rpx;
  }

  .tips {
    margin-top: 20rpx;
    text-align: center;
    font-size: 24rpx;
    color: var(--v2-text-muted, #786f66);
  }
</style>
