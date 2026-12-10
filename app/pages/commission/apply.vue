<!-- 团长申请与审核状态页（FR-080） -->
<template>
  <s-layout title="团长申请" navbar="normal">
    <view class="apply-page">
      <s-state-view
        v-if="state.loading"
        status="loading"
        title="加载中"
        description="正在查询团长申请状态..."
      />
      <template v-else>
        <!-- 审核状态横幅 -->
        <view class="status-card">
          <view class="status-label">当前团长身份状态</view>
          <view class="status-title">{{ state.info.statusName || '未申请' }}</view>
          <view class="status-policy">
            单层推广佣金比例 {{ state.info.commissionRatePercent || 10 }}% · 审核通过后开放专属推广与提现能力（不含多级团队）
          </view>

          <view v-if="state.info.applyStatus === 'REJECTED' && state.info.auditReason" class="reason-box">
            驳回原因：{{ state.info.auditReason }}
          </view>
          <view v-if="state.info.applyStatus === 'DISABLED'" class="reason-box">
            团长资格已停用{{ state.info.auditReason ? '：' + state.info.auditReason : '' }}，历史结算记录不受影响。
          </view>
          <view v-if="state.info.applyStatus === 'APPROVED'" class="approved-actions">
            <button class="primary-btn" @tap="goCaptainCenter">进入团长中心</button>
          </view>
        </view>

        <!-- 申请表（未申请或已驳回/已停用时可提交） -->
        <view v-if="canSubmit" class="form-card">
          <view class="form-title">填写团长申请资料（最小化采集）</view>
          <view class="form-item">
            <text class="label">真实姓名</text>
            <input v-model="state.form.realName" class="input" placeholder="请输入真实姓名" maxlength="32" />
          </view>
          <view class="form-item">
            <text class="label">联系方式</text>
            <input v-model="state.form.contactInfo" class="input" placeholder="请输入手机号或微信号" maxlength="64" />
          </view>
          <view class="form-item">
            <text class="label">申请说明</text>
            <textarea
              v-model="state.form.applyReason"
              class="textarea"
              placeholder="简述您的社群或推广渠道说明（选填）"
              maxlength="200"
            />
          </view>

          <view class="agreement-row" @tap="state.agreed = !state.agreed">
            <view :class="['checkbox', { checked: state.agreed }]">{{ state.agreed ? '✓' : '' }}</view>
            <text class="agreement-text">
              我已阅读并同意《杯间酒里团长单层推广合作协议 V2.0》，知悉普通会员积分推荐与团长现金佣金独立核算，无多级分销。
            </text>
          </view>

          <button class="primary-btn" :loading="state.submitting" @tap="handleSubmit">提交团长申请</button>
        </view>

        <!-- 待审核提示 -->
        <view v-else-if="state.info.applyStatus === 'PENDING'" class="pending-card">
          <view class="pending-title">您的团长申请正在审核中</view>
          <view class="pending-desc">
            审核通过前，您仍可正常使用「普通会员单层积分推荐」分享好友赚积分；审核结果出来后将在此页同步展示。
          </view>
          <button class="ghost-btn" @tap="goReferral">去使用普通会员积分推荐</button>
        </view>
      </template>
    </view>
  </s-layout>
</template>

<script setup>
  import { computed, reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import BrokerageApi from '@/sheep/api/trade/brokerage';

  const state = reactive({
    loading: true,
    submitting: false,
    agreed: false,
    info: {
      applyStatus: 'UNAPPLIED',
      statusName: '未申请',
      auditReason: '',
      commissionRatePercent: 10,
    },
    form: {
      realName: '',
      contactInfo: '',
      applyReason: '',
    },
  });

  const canSubmit = computed(() =>
    ['UNAPPLIED', 'REJECTED'].includes(state.info.applyStatus),
  );

  const loadApply = async () => {
    state.loading = true;
    try {
      const res = await BrokerageApi.getMyCaptainApply();
      if (res.code === 0 && res.data) {
        state.info = res.data;
        if (res.data.realName) state.form.realName = res.data.realName;
        if (res.data.contactInfo) state.form.contactInfo = res.data.contactInfo;
        if (res.data.applyReason) state.form.applyReason = res.data.applyReason;
      }
    } finally {
      state.loading = false;
    }
  };

  const handleSubmit = async () => {
    if (!state.form.realName.trim()) {
      uni.showToast({ title: '请填写真实姓名', icon: 'none' });
      return;
    }
    if (!state.form.contactInfo.trim()) {
      uni.showToast({ title: '请填写联系方式', icon: 'none' });
      return;
    }
    if (!state.agreed) {
      uni.showToast({ title: '请先阅读并同意团长合作协议', icon: 'none' });
      return;
    }
    state.submitting = true;
    try {
      const res = await BrokerageApi.submitCaptainApply({
        realName: state.form.realName.trim(),
        contactInfo: state.form.contactInfo.trim(),
        applyReason: state.form.applyReason.trim(),
        agreementVersion: 'V2.0',
      });
      if (res.code === 0) {
        uni.showToast({ title: '申请已提交，等待审核', icon: 'success' });
        await loadApply();
      }
    } finally {
      state.submitting = false;
    }
  };

  const goCaptainCenter = () => {
    uni.redirectTo({ url: '/pages/commission/index' });
  };

  const goReferral = () => {
    uni.navigateTo({ url: '/pages/referral/index' });
  };

  onShow(() => {
    loadApply();
  });
</script>

<style lang="scss" scoped>
  .apply-page {
    padding: 24rpx;
    min-height: 100vh;
    background: #f9f7f5;
  }

  .status-card {
    background: linear-gradient(135deg, #70776b 0%, #545a50 100%);
    color: #f9f7f5;
    border-radius: 20rpx;
    padding: 32rpx;
    margin-bottom: 24rpx;
  }

  .status-label {
    font-size: 22rpx;
    color: rgba(249, 247, 245, 0.72);
    margin-bottom: 8rpx;
  }

  .status-title {
    font-size: 40rpx;
    font-weight: 600;
    color: #d8cfc4;
    margin-bottom: 12rpx;
  }

  .status-policy {
    font-size: 24rpx;
    line-height: 1.6;
    color: rgba(249, 247, 245, 0.85);
  }

  .reason-box {
    margin-top: 20rpx;
    padding: 16rpx 20rpx;
    border-radius: 12rpx;
    background: rgba(231, 76, 60, 0.18);
    color: #ffd4cf;
    font-size: 24rpx;
    line-height: 1.5;
  }

  .approved-actions {
    margin-top: 24rpx;
  }

  .form-card,
  .pending-card {
    background: #ffffff;
    border-radius: 16rpx;
    padding: 28rpx;
  }

  .form-title,
  .pending-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #332f2c;
    margin-bottom: 20rpx;
  }

  .pending-desc {
    font-size: 26rpx;
    line-height: 1.6;
    color: #4d4844;
    margin-bottom: 24rpx;
  }

  .form-item {
    margin-bottom: 24rpx;
  }

  .label {
    display: block;
    font-size: 26rpx;
    color: #332f2c;
    margin-bottom: 10rpx;
  }

  .input,
  .textarea {
    width: 100%;
    box-sizing: border-box;
    background: #f9f7f5;
    border: 1px solid #e7e1d8;
    border-radius: 12rpx;
    padding: 18rpx 20rpx;
    font-size: 26rpx;
    color: #332f2c;
  }

  .textarea {
    height: 160rpx;
  }

  .agreement-row {
    display: flex;
    align-items: flex-start;
    gap: 14rpx;
    margin-bottom: 28rpx;
  }

  .checkbox {
    width: 34rpx;
    height: 34rpx;
    border-radius: 8rpx;
    border: 1px solid #cfc6ba;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22rpx;
    flex-shrink: 0;
    margin-top: 4rpx;
    &.checked {
      background: #545a50;
      border-color: #545a50;
      color: #ffffff;
    }
  }

  .agreement-text {
    font-size: 22rpx;
    line-height: 1.6;
    color: #6e6761;
  }

  .primary-btn {
    width: 100%;
    height: 80rpx;
    line-height: 80rpx;
    border-radius: 40rpx;
    background: #545a50;
    color: #f9f7f5;
    font-size: 28rpx;
    font-weight: 600;
  }

  .ghost-btn {
    width: 100%;
    height: 76rpx;
    line-height: 76rpx;
    border-radius: 38rpx;
    background: #f9f7f5;
    color: #545a50;
    border: 1px solid #d8cfc4;
    font-size: 26rpx;
  }
</style>
