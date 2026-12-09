<!-- 普通会员单层积分推荐页（FR-070 ~ FR-072） -->
<template>
  <s-layout title="推荐有礼" navbar="normal">
    <view class="referral-page">
      <s-state-view
        v-if="state.loadStatus === 'loading'"
        status="loading"
        title="加载中"
        description="正在获取个人推荐入口与积分规则..."
      />
      <s-state-view
        v-else-if="state.loadStatus === 'error'"
        status="error"
        title="加载失败"
        description="未能获取推荐信息，请稍后重试"
        action-text="重新加载"
        @action="loadData"
      />
      <template v-else>
        <!-- 个人推荐码与规则卡片（仅展示积分，无现金佣金/团队入口） -->
        <view class="hero-card">
          <view class="hero-tag">单层积分推荐</view>
          <view class="hero-title">邀请新客首购 · 赚取商城积分</view>
          <view class="hero-desc">{{ state.entry.ruleSummary }}</view>

          <view class="code-box">
            <view class="code-label">我的专属推荐码</view>
            <view class="code-row">
              <text class="code-text">{{ state.entry.entryCode || '--' }}</text>
              <button class="copy-btn" @tap="copyEntryCode">复制推荐码</button>
            </view>
            <view class="share-path">分享路径：{{ state.entry.sharePath }}</view>
          </view>

          <view class="action-row">
            <button class="primary-btn" @tap="copyShareLink">复制分享链接</button>
            <button class="ghost-btn" open-type="share">分享给微信好友</button>
          </view>
        </view>

        <!-- 积分推荐统计（仅限单层人数与积分） -->
        <view class="stat-grid">
          <view class="stat-item">
            <view class="stat-value">{{ state.entry.totalInvitedCount || 0 }}</view>
            <view class="stat-label">已关联新客（单层）</view>
          </view>
          <view class="stat-item">
            <view class="stat-value">{{ state.entry.totalRewardPoint || 0 }}</view>
            <view class="stat-label">累计获得积分</view>
          </view>
          <view class="stat-item">
            <view class="stat-value">{{ state.entry.rewardPoint || 50 }}</view>
            <view class="stat-label">每单首购奖励积分</view>
          </view>
        </view>

        <!-- 单层推荐记录与积分状态 -->
        <view class="list-card">
          <view class="section-header">
            <text class="section-title">推荐记录与积分状态</text>
            <text class="section-tip">关系建立不代表已获奖，需新客完成有效首购</text>
          </view>

          <s-state-view
            v-if="state.records.length === 0"
            status="empty"
            title="暂无推荐记录"
            description="分享您的专属推荐码，新客注册并完成有效首购后即可获得积分"
          />

          <view v-else class="record-list">
            <view v-for="item in state.records" :key="item.id" class="record-item">
              <view class="record-top">
                <view class="invitee-info">
                  <text class="invitee-name">{{ item.inviteeNickname || '新客会员' }}</text>
                  <text v-if="item.inviteeMobile" class="invitee-mobile">{{ item.inviteeMobile }}</text>
                </view>
                <text :class="['status-badge', statusClass(item.status)]">{{ item.statusName }}</text>
              </view>
              <view class="record-meta">
                <text>奖励积分：{{ item.status === 'REWARDED' ? `+${item.rewardPoint} 积分` : item.status === 'REVOKED' ? '已退款扣回' : '待有效首购达成' }}</text>
                <text v-if="item.firstOrderId">首购单号：#{{ item.firstOrderId }}</text>
              </view>
              <view v-if="item.remark" class="record-remark">{{ item.remark }}</view>
            </view>
          </view>
        </view>
      </template>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import ReferralApi from '@/sheep/api/trade/referral';

  const state = reactive({
    loadStatus: 'loading',
    entry: {
      entryCode: '',
      sharePath: '',
      ruleSummary: '',
      minFirstOrderCent: 100,
      rewardPoint: 50,
      totalInvitedCount: 0,
      totalRewardPoint: 0,
    },
    records: [],
  });

  const statusClass = (status) => {
    if (status === 'REWARDED') return 'badge-success';
    if (status === 'REVOKED' || status === 'REJECTED') return 'badge-danger';
    return 'badge-pending';
  };

  const loadData = async () => {
    state.loadStatus = 'loading';
    try {
      const [entryRes, pageRes] = await Promise.all([
        ReferralApi.getMyEntry(),
        ReferralApi.getReferralPage({ pageNo: 1, pageSize: 20 }),
      ]);
      if (entryRes.code === 0 && entryRes.data) {
        state.entry = entryRes.data;
      }
      if (pageRes.code === 0 && pageRes.data) {
        state.records = pageRes.data.list || [];
      }
      state.loadStatus = 'ready';
    } catch (e) {
      state.loadStatus = 'error';
    }
  };

  const copyEntryCode = () => {
    if (!state.entry.entryCode) return;
    uni.setClipboardData({
      data: state.entry.entryCode,
      success: () => uni.showToast({ title: '推荐码已复制', icon: 'success' }),
    });
  };

  const copyShareLink = () => {
    if (!state.entry.sharePath) return;
    uni.setClipboardData({
      data: state.entry.sharePath,
      success: () => uni.showToast({ title: '推荐链接已复制', icon: 'success' }),
    });
  };

  onShow(() => {
    loadData();
  });
</script>

<style lang="scss" scoped>
  .referral-page {
    padding: 24rpx;
    min-height: 100vh;
    background: #f8f5f0;
  }

  .hero-card {
    background: linear-gradient(135deg, #2d1f18 0%, #5a3825 100%);
    color: #f9efe2;
    border-radius: 20rpx;
    padding: 32rpx;
    margin-bottom: 24rpx;
  }

  .hero-tag {
    display: inline-block;
    font-size: 22rpx;
    padding: 6rpx 16rpx;
    border-radius: 999rpx;
    background: rgba(212, 169, 106, 0.25);
    color: #f2cf94;
    margin-bottom: 16rpx;
  }

  .hero-title {
    font-size: 36rpx;
    font-weight: 600;
    margin-bottom: 12rpx;
  }

  .hero-desc {
    font-size: 24rpx;
    line-height: 1.6;
    color: rgba(249, 239, 226, 0.85);
    margin-bottom: 24rpx;
  }

  .code-box {
    background: rgba(255, 255, 255, 0.08);
    border-radius: 16rpx;
    padding: 20rpx 24rpx;
    margin-bottom: 24rpx;
  }

  .code-label {
    font-size: 22rpx;
    color: rgba(249, 239, 226, 0.7);
    margin-bottom: 8rpx;
  }

  .code-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .code-text {
    font-size: 40rpx;
    font-weight: 700;
    letter-spacing: 4rpx;
    color: #f4d39b;
  }

  .copy-btn {
    margin: 0;
    font-size: 24rpx;
    padding: 8rpx 20rpx;
    line-height: 1.4;
    border-radius: 999rpx;
    background: #d4a96a;
    color: #2d1f18;
  }

  .share-path {
    margin-top: 10rpx;
    font-size: 22rpx;
    color: rgba(249, 239, 226, 0.65);
    word-break: break-all;
  }

  .action-row {
    display: flex;
    gap: 16rpx;
  }

  .primary-btn,
  .ghost-btn {
    flex: 1;
    height: 76rpx;
    line-height: 76rpx;
    border-radius: 38rpx;
    font-size: 26rpx;
    font-weight: 500;
  }

  .primary-btn {
    background: #d4a96a;
    color: #2d1f18;
  }

  .ghost-btn {
    background: transparent;
    border: 1px solid rgba(242, 207, 148, 0.5);
    color: #f9efe2;
  }

  .stat-grid {
    display: flex;
    background: #ffffff;
    border-radius: 16rpx;
    padding: 28rpx 16rpx;
    margin-bottom: 24rpx;
  }

  .stat-item {
    flex: 1;
    text-align: center;
  }

  .stat-value {
    font-size: 36rpx;
    font-weight: 700;
    color: #3a261b;
    margin-bottom: 6rpx;
  }

  .stat-label {
    font-size: 22rpx;
    color: #8c7b70;
  }

  .list-card {
    background: #ffffff;
    border-radius: 16rpx;
    padding: 28rpx;
  }

  .section-header {
    display: flex;
    flex-direction: column;
    margin-bottom: 20rpx;
  }

  .section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #2c1e16;
  }

  .section-tip {
    font-size: 22rpx;
    color: #9c8c82;
    margin-top: 6rpx;
  }

  .record-item {
    border-bottom: 1px solid #f2ece6;
    padding: 20rpx 0;
    &:last-child {
      border-bottom: none;
    }
  }

  .record-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10rpx;
  }

  .invitee-name {
    font-size: 28rpx;
    font-weight: 500;
    color: #2c1e16;
    margin-right: 12rpx;
  }

  .invitee-mobile {
    font-size: 24rpx;
    color: #8c7b70;
  }

  .status-badge {
    font-size: 22rpx;
    padding: 4rpx 14rpx;
    border-radius: 999rpx;
  }

  .badge-success {
    background: #e9f7ef;
    color: #1e8449;
  }

  .badge-pending {
    background: #fef5e7;
    color: #b7791f;
  }

  .badge-danger {
    background: #fdedec;
    color: #c0392b;
  }

  .record-meta {
    display: flex;
    justify-content: space-between;
    font-size: 24rpx;
    color: #665850;
  }

  .record-remark {
    margin-top: 8rpx;
    font-size: 22rpx;
    color: #9c8c82;
  }
</style>
