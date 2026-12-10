<template>
  <s-layout title="任务中心">
    <view class="task-page">
      <view class="hero">
        <view class="hero-title">完成任务，领取专属权益</view>
        <view class="hero-sub">新人券、复购券与积分，完成即领</view>
      </view>

      <view v-if="state.loading" class="state-text">加载中...</view>
      <view v-else-if="state.list.length === 0" class="state-text">暂无可参与的任务</view>

      <view v-for="task in state.list" :key="task.id" class="task-card" :class="{ done: task.status === 3 }">
        <view class="task-head">
          <view class="task-name">{{ task.name }}</view>
          <view class="task-status" :class="statusClass(task.status)">{{ statusText(task.status) }}</view>
        </view>
        <view class="task-desc">{{ task.description }}</view>
        <view class="task-foot">
          <view class="reward">
            <text v-if="task.rewardPoint" class="reward-item">+{{ task.rewardPoint }} 积分</text>
            <text v-if="task.rewardCouponCount" class="reward-item">+{{ task.rewardCouponCount }} 张优惠券</text>
          </view>
          <button
            v-if="task.status === 2"
            class="ss-reset-button claim-btn"
            :disabled="state.claiming"
            @tap="onClaim(task)"
          >
            领取
          </button>
          <text v-else-if="task.status === 3" class="claimed-text">已领取</text>
          <text v-else class="todo-text">未完成</text>
        </view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import TaskApi from '@/sheep/api/trade/task';

  const state = reactive({
    loading: true,
    claiming: false,
    list: [],
  });

  onShow(async () => {
    await loadTasks();
  });

  async function loadTasks() {
    state.loading = true;
    const res = await TaskApi.getTaskList();
    state.loading = false;
    if (res.code === 0) {
      state.list = res.data || [];
    }
  }

  async function onClaim(task) {
    if (state.claiming) return;
    state.claiming = true;
    const res = await TaskApi.claimTask(task.id);
    state.claiming = false;
    if (res.code === 0) {
      sheep.$helper.toast('领取成功，奖励已发放');
      await loadTasks();
    } else {
      sheep.$helper.toast(res.msg || '领取失败');
    }
  }

  function statusText(status) {
    return { 1: '未完成', 2: '可领取', 3: '已领取' }[status] || '-';
  }

  function statusClass(status) {
    return { 1: 'todo', 2: 'claimable', 3: 'done' }[status] || '';
  }
</script>

<style lang="scss" scoped>
  .task-page {
    min-height: 100vh;
    padding: 24rpx;
    box-sizing: border-box;
    background: #f7f4ee;
  }

  .hero {
    padding: 36rpx 32rpx;
    border-radius: 20rpx;
    background: #16312b;
    color: #f7f4ee;

    .hero-title {
      font-size: 34rpx;
      font-weight: 600;
    }

    .hero-sub {
      margin-top: 10rpx;
      font-size: 24rpx;
      color: #c9a227;
    }
  }

  .state-text {
    padding: 100rpx 0;
    text-align: center;
    color: var(--v2-text-muted, #786f66);
    font-size: 26rpx;
  }

  .task-card {
    margin-top: 20rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;

    &.done {
      opacity: 0.72;
    }
  }

  .task-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .task-name {
    font-size: 30rpx;
    font-weight: 600;
    color: #16312b;
  }

  .task-status {
    padding: 4rpx 16rpx;
    border-radius: 16rpx;
    font-size: 22rpx;

    &.claimable {
      background: #16312b;
      color: #f7f4ee;
    }

    &.todo {
      background: #f2f2f2;
      color: var(--v2-text-muted, #786f66);
    }

    &.done {
      background: #f1ede4;
      color: #8a7b52;
    }
  }

  .task-desc {
    margin-top: 12rpx;
    font-size: 24rpx;
    color: #888;
    line-height: 1.5;
  }

  .task-foot {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 20rpx;
  }

  .reward-item {
    margin-right: 16rpx;
    font-size: 24rpx;
    color: #c9a227;
  }

  .claim-btn {
    height: 64rpx;
    line-height: 64rpx;
    padding: 0 40rpx;
    border-radius: 32rpx;
    background: #16312b;
    color: #f7f4ee;
    font-size: 26rpx;
  }

  .claimed-text,
  .todo-text {
    font-size: 24rpx;
    color: var(--v2-text-muted, #786f66);
  }
</style>
