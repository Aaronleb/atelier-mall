<template>
  <s-layout title="我的发票">
    <view class="invoice-page">
      <view v-if="state.loading" class="state-text">加载中...</view>
      <view v-else-if="state.list.length === 0" class="state-text">
        暂无发票记录，可在订单详情中申请开票
      </view>
      <view v-for="item in state.list" :key="item.id" class="invoice-card">
        <view class="card-head">
          <view class="ss-font-30 font-bold">{{ item.title }}</view>
          <view class="status" :class="statusClass(item.status)">{{ statusText(item.status) }}</view>
        </view>
        <view class="row"><text>订单编号</text><text>{{ item.orderId }}</text></view>
        <view class="row"><text>开票金额</text><text>￥{{ fen2yuan(item.amount) }}</text></view>
        <view class="row" v-if="item.taxNo"><text>税号</text><text>{{ item.taxNo }}</text></view>
        <view class="row"><text>申请时间</text><text>{{ item.createTime }}</text></view>
        <view class="row" v-if="item.remark"><text>备注</text><text>{{ item.remark }}</text></view>
        <view class="file" v-if="item.fileUrl" @tap="openFile(item.fileUrl)">
          查看电子发票
        </view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import InvoiceApi from '@/sheep/api/trade/invoice';
  import { fen2yuan } from '@/sheep/hooks/useGoods';

  const state = reactive({
    loading: true,
    list: [],
  });

  onShow(async () => {
    state.loading = true;
    const res = await InvoiceApi.getInvoiceList();
    state.loading = false;
    if (res.code === 0) {
      state.list = res.data || [];
    }
  });

  function statusText(status) {
    return { 0: '待开票', 1: '已开票', 2: '已驳回' }[status] || '-';
  }

  function statusClass(status) {
    return { 0: 'wait', 1: 'done', 2: 'rejected' }[status] || '';
  }

  function openFile(url) {
    sheep.$router.go('/pages/public/webview', { url });
  }
</script>

<style lang="scss" scoped>
  .invoice-page {
    min-height: 100vh;
    padding: 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .state-text {
    padding: 120rpx 0;
    text-align: center;
    color: var(--v2-text-muted, #786f66);
    font-size: 26rpx;
  }

  .invoice-card {
    margin-bottom: 20rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;
  }

  .card-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16rpx;
  }

  .status {
    padding: 6rpx 20rpx;
    border-radius: 20rpx;
    font-size: 22rpx;

    &.wait {
      background: #fff4e5;
      color: #d48806;
    }

    &.done {
      background: #e8f5ee;
      color: #16312b;
    }

    &.rejected {
      background: #fdecec;
      color: #d93025;
    }
  }

  .row {
    display: flex;
    justify-content: space-between;
    padding: 10rpx 0;
    font-size: 26rpx;
    color: var(--v2-text-secondary, #605a54);
  }

  .file {
    margin-top: 16rpx;
    padding-top: 16rpx;
    border-top: 1rpx solid #f2f2f2;
    color: #16312b;
    font-size: 26rpx;
    text-align: right;
  }
</style>
