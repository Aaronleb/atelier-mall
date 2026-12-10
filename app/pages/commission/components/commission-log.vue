<!-- 分销首页：明细列表 -->
<template>
  <view class="distribution-log-wrap">
    <view class="section-heading">
      <text class="title">最近动态</text>
      <text class="subtitle">佣金与结算记录</text>
    </view>
    <scroll-view
      scroll-y="true"
      @scrolltolower="loadmore"
      class="scroll-box log-scroll"
      scroll-with-animation="true"
    >
      <view v-if="state.pagination.list">
        <view class="log-item-box" v-for="item in state.pagination.list" :key="item.id">
          <view class="log-marker" aria-hidden="true" />
          <view class="log-content">
            <view class="log-text">{{ item.title }}</view>
            <view class="log-meta">
              <text class="log-amount">{{ fen2yuan(item.price) }} 元</text>
              <text class="log-time">{{ dayjs(item.createTime).fromNow() }}</text>
            </view>
          </view>
        </view>
      </view>

      <uni-load-more
        v-if="state.pagination.total > 0"
        :status="state.loadStatus"
        color="#706963"
        @tap="loadmore"
      />
    </scroll-view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { reactive } from 'vue';
  import { concat } from '@/sheep/helper/lodash';
  import dayjs from 'dayjs';
  import BrokerageApi from '@/sheep/api/trade/brokerage';
  import { fen2yuan } from '../../../sheep/hooks/useGoods';

  const state = reactive({
    loadStatus: '',
    pagination: {
      list: [],
      total: 0,
      pageNo: 1,
      pageSize: 8,
    },
  });

  async function getLog() {
    state.loadStatus = 'loading';
    const { code, data } = await BrokerageApi.getBrokerageRecordPage({
      pageNo: state.pagination.pageNo,
      pageSize: state.pagination.pageSize,
    });
    if (code !== 0) {
      return;
    }
    state.pagination.list = concat(state.pagination.list, data.list);
    state.pagination.total = data.total;
    state.loadStatus = state.pagination.list.length < state.pagination.total ? 'more' : 'noMore';
  }

  getLog();

  function loadmore() {
    if (state.loadStatus === 'noMore') {
      return;
    }
    state.pagination.pageNo++;
    getLog();
  }
</script>

<style lang="scss" scoped>
  .distribution-log-wrap {
    width: 694rpx;
    margin: 28rpx auto;
    border-radius: 20rpx;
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

  .log-scroll {
    height: 600rpx;
    background: #ffffff;
    border: 1rpx solid #e7e1d8;
    padding: 8rpx 24rpx 0;
    box-sizing: border-box;
    border-radius: 20rpx;
  }

  .log-item-box {
    display: flex;
    align-items: flex-start;
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f1ede8;
  }

  .log-marker {
    flex: none;
    width: 12rpx;
    height: 12rpx;
    margin: 14rpx 20rpx 0 0;
    border-radius: 50%;
    background: #70776b;
  }

  .log-content {
    flex: 1;
    min-width: 0;
  }

  .log-text {
    color: #4d4844;
    font-size: 25rpx;
    line-height: 1.5;
    overflow-wrap: break-word;
  }

  .log-meta {
    display: flex;
    justify-content: space-between;
    gap: 20rpx;
    margin-top: 12rpx;
    font-size: 22rpx;
  }

  .log-amount {
    color: #92574f;
    font-variant-numeric: tabular-nums;
  }

  .log-time {
    flex: none;
    color: #706963;
  }
</style>
