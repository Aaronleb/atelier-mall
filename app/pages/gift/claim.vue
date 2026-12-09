<template>
  <s-layout title="领取礼物">
    <view class="v2-page claim-page">
      <s-state-view
        v-if="state.loading"
        status="loading"
        title="礼物信息加载中"
        description="正在核验单笔礼物状态，请稍候"
        full-height
      />
      <s-state-view
        v-else-if="state.error"
        status="error"
        title="礼物暂不可领取"
        :description="state.error"
        action-text="重新加载"
        full-height
        @retry="getGiftInfo"
      />
      <view v-else class="claim-content">
        <!-- 礼物卡片（隐私隔离：仅展示单笔礼物信息，价格受规则控制） -->
        <view class="gift-card">
          <image class="gift-img" :src="state.info.picUrl" mode="aspectFill" />
          <view class="gift-info">
            <view class="gift-name v2-heading">{{ state.info.spuName || '杯间酒里精选礼赠' }}</view>
            <view class="gift-meta">数量 × {{ state.info.count || 1 }}</view>
            <view v-if="state.info.showPrice && state.info.payPrice != null" class="gift-price">
              礼品价值：¥{{ formatPrice(state.info.payPrice) }}
            </view>
            <view class="blessing">“{{ state.info.giftMessage || '一份心意，请查收' }}”</view>
            <view class="gift-sender">来自 {{ state.info.buyerName || '品牌好友' }}</view>
          </view>
        </view>

        <!-- 酒类合规提示（FR-061） -->
        <view v-if="state.info.requireAdultTip !== false" class="adult-tip">
          <text class="adult-tip-badge">成年人专享</text>
          <text class="adult-tip-text">
            本礼品含酒类商品，仅向年满 18 周岁的成年人提供；未成年人请勿领取或饮用。
          </text>
        </view>

        <!-- 有效待领取状态 -->
        <view v-if="state.info.claimable" class="form-card">
          <view class="card-title v2-heading">填写收货信息</view>
          <view v-if="state.info.expireTime" class="expire-tip">
            请在 {{ formatDateTime(state.info.expireTime) }} 前完成领取，逾期将自动取消并原路退款给送礼人。
          </view>

          <!-- 登录连续性引导：先写入 giftContext 再登录，登录后回到同一礼物 -->
          <view v-if="!isLogin" class="login-guide">
            <view class="login-guide-text">
              登录后领取可随时在本人账号下查看礼物进度与物流轨迹，且严格隔离送礼人隐私。
            </view>
            <button class="v2-btn-secondary login-guide-btn" @tap="goLoginWithGiftContext">
              登录并绑定收礼身份
            </button>
          </view>

          <view class="field-group">
            <text class="field-label">收货人姓名</text>
            <input
              v-model="state.form.receiverName"
              class="input"
              :class="{ 'input-error': state.fieldErrors.receiverName }"
              placeholder="请输入收货人姓名"
              @input="state.fieldErrors.receiverName = ''"
            />
            <text v-if="state.fieldErrors.receiverName" class="error-msg">
              {{ state.fieldErrors.receiverName }}
            </text>
          </view>

          <view class="field-group">
            <text class="field-label">联系电话（仅用于快递派送与物流通知）</text>
            <input
              v-model="state.form.receiverMobile"
              class="input"
              :class="{ 'input-error': state.fieldErrors.receiverMobile }"
              type="number"
              maxlength="11"
              placeholder="请输入 11 位手机号"
              @input="state.fieldErrors.receiverMobile = ''"
            />
            <text v-if="state.fieldErrors.receiverMobile" class="error-msg">
              {{ state.fieldErrors.receiverMobile }}
            </text>
          </view>

          <view class="field-group">
            <text class="field-label">所在地区</text>
            <view
              class="input region"
              :class="{ 'input-error': state.fieldErrors.receiverAreaId }"
              @tap="state.showRegion = true"
            >
              {{ state.form.areaName || '请选择省 / 市 / 区' }}
            </view>
            <text v-if="state.fieldErrors.receiverAreaId" class="error-msg">
              {{ state.fieldErrors.receiverAreaId }}
            </text>
          </view>

          <view class="field-group">
            <text class="field-label">详细地址</text>
            <input
              v-model="state.form.receiverDetailAddress"
              class="input"
              :class="{ 'input-error': state.fieldErrors.receiverDetailAddress }"
              placeholder="街道、小区、楼栋、门牌号"
              @input="state.fieldErrors.receiverDetailAddress = ''"
            />
            <text v-if="state.fieldErrors.receiverDetailAddress" class="error-msg">
              {{ state.fieldErrors.receiverDetailAddress }}
            </text>
          </view>

          <button
            class="v2-btn-primary submit-btn"
            :disabled="state.submitting"
            @tap="onSubmit"
          >
            {{ state.submitting ? '提交中...' : '确认领取礼物' }}
          </button>
          <view class="privacy-note">
            您的手机号与地址仅用于本次礼品履约，送礼人仅可见脱敏后的收货状态。
          </view>
        </view>

        <!-- 已领取状态（展示收礼人视角状态与授权物流） -->
        <view v-else-if="state.info.giftStatus === 'CLAIMED'" class="done-card">
          <view class="status-pill status-success">已领取</view>
          <view class="card-title v2-heading">礼物已成功领取</view>
          <view class="done-row">收货人：{{ state.roleDetail?.receiverName || state.info.receiverName || '已填写' }}</view>
          <view v-if="state.roleDetail?.receiverDetailAddress" class="done-row">
            收货地址：{{ state.roleDetail.receiverDetailAddress }}
          </view>

          <view v-if="state.roleDetail" class="logistics-box">
            <view class="logistics-title">物流与履约进度</view>
            <view v-if="state.roleDetail.logisticsNo" class="done-row">
              物流单号：{{ state.roleDetail.logisticsNo }}
            </view>
            <view v-if="state.roleDetail.logisticsTracks && state.roleDetail.logisticsTracks.length > 0">
              <view
                v-for="(track, idx) in state.roleDetail.logisticsTracks"
                :key="idx"
                class="track-item"
              >
                <view class="track-content">{{ track.content }}</view>
                <view class="track-time">{{ track.time }}</view>
              </view>
            </view>
            <view v-else class="done-sub">
              {{ state.roleDetail.logisticsUnavailableReason || '品牌方将尽快安排发货，请稍后刷新查看' }}
            </view>
          </view>
          <view v-else class="done-sub">品牌方将尽快安排发货，登录收礼账号可查看本人授权物流轨迹。</view>

          <button class="v2-btn-secondary action-btn" @tap="goMall">逛逛品牌商城</button>
        </view>

        <!-- 不可领取状态（未支付 / 超时 / 取消 / 已退款） -->
        <view v-else class="done-card">
          <view class="status-pill status-warn">{{ statusLabel(state.info.giftStatus) }}</view>
          <view class="card-title v2-heading">当前礼物不可领取</view>
          <view class="done-sub">
            {{ state.info.unavailableReason || '该礼物已失效、取消或退款，无法继续领取' }}
          </view>
          <button class="v2-btn-secondary action-btn" @tap="goMall">返回杯间酒里商城</button>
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
  import { computed, reactive } from 'vue';
  import { onLoad, onShow } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import GiftApi from '@/sheep/api/trade/gift';
  import AreaApi from '@/sheep/api/system/area';

  const GIFT_STATUS_LABELS = {
    UNPAID: '待支付',
    UNCLAIMED: '待领取',
    CLAIMED: '已领取',
    EXPIRED: '已超时',
    CANCELED: '已取消',
    REFUNDED: '已退款',
  };

  const isLogin = computed(() => Boolean(sheep.$store('user').isLogin));

  const state = reactive({
    loading: true,
    submitting: false,
    error: '',
    token: '',
    info: {},
    roleDetail: null,
    showRegion: false,
    form: {
      receiverName: '',
      receiverMobile: '',
      areaName: '',
      receiverAreaId: 0,
      receiverDetailAddress: '',
    },
    fieldErrors: {
      receiverName: '',
      receiverMobile: '',
      receiverAreaId: '',
      receiverDetailAddress: '',
    },
  });

  onLoad(async (options) => {
    const savedCtx = sheep.$store('user').consumeGiftContext?.();
    state.token = options?.token || savedCtx?.giftToken || '';
    if (!state.token) {
      state.loading = false;
      state.error = '礼赠链接不完整，请从好友分享的卡片重新进入';
      return;
    }
    await getGiftInfo();
    getAreaData();
  });

  onShow(async () => {
    // 登录后回到同一礼物页面，自动恢复礼物上下文并刷新最新状态
    const savedCtx = sheep.$store('user').consumeGiftContext?.();
    if (savedCtx?.giftToken && !state.token) {
      state.token = savedCtx.giftToken;
    }
    if (state.token && !state.loading) {
      await getGiftInfo();
    }
  });

  async function getGiftInfo() {
    state.loading = true;
    state.error = '';
    const res = await GiftApi.getGiftInfo(state.token);
    state.loading = false;
    if (res.code === 0) {
      state.info = res.data || {};
      if (isLogin.value && state.info.giftStatus === 'CLAIMED') {
        await fetchRoleDetail();
      }
    } else {
      state.error = res.msg || '礼物不存在或链接已失效';
    }
  }

  async function fetchRoleDetail() {
    const res = await GiftApi.getGiftDetailByRole({ token: state.token });
    if (res.code === 0) {
      state.roleDetail = res.data || null;
    }
  }

  function goLoginWithGiftContext() {
    // 严格遵守 Wave 0 上下文恢复契约：先写入 giftToken 再跳转登录
    sheep.$store('user').setGiftContext({ giftToken: state.token });
    sheep.$router.go('/pages/index/login');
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
    state.fieldErrors.receiverAreaId = '';
    state.showRegion = false;
  }

  function validateForm() {
    // 仅重置错误提示，绝不清空用户已填写的表单字段（FR-061）
    state.fieldErrors.receiverName = '';
    state.fieldErrors.receiverMobile = '';
    state.fieldErrors.receiverAreaId = '';
    state.fieldErrors.receiverDetailAddress = '';

    let valid = true;
    if (!state.form.receiverName.trim()) {
      state.fieldErrors.receiverName = '请填写收货人姓名';
      valid = false;
    }
    if (!/^1[3-9]\d{9}$/.test(state.form.receiverMobile.trim())) {
      state.fieldErrors.receiverMobile = '请填写正确的 11 位手机号码';
      valid = false;
    }
    if (!state.form.receiverAreaId) {
      state.fieldErrors.receiverAreaId = '请选择所在省市区';
      valid = false;
    }
    if (!state.form.receiverDetailAddress.trim()) {
      state.fieldErrors.receiverDetailAddress = '请填写详细收货地址';
      valid = false;
    }
    return valid;
  }

  async function onSubmit() {
    if (state.submitting) {
      return;
    }
    if (!validateForm()) {
      sheep.$helper.toast('请检查标红字段后重新提交');
      return;
    }
    state.submitting = true;
    const res = await GiftApi.claimGift({
      token: state.token,
      receiverName: state.form.receiverName.trim(),
      receiverMobile: state.form.receiverMobile.trim(),
      receiverAreaId: state.form.receiverAreaId,
      receiverDetailAddress: state.form.receiverDetailAddress.trim(),
    });
    state.submitting = false;
    if (res.code === 0) {
      sheep.$helper.toast('领取成功，礼物将尽快发出');
      await getGiftInfo();
    } else {
      sheep.$helper.toast(res.msg || '领取失败，请刷新状态后重试');
      await getGiftInfo();
    }
  }

  function statusLabel(code) {
    return GIFT_STATUS_LABELS[code] || '状态更新中';
  }

  function formatPrice(cent) {
    return (Number(cent || 0) / 100).toFixed(2);
  }

  function formatDateTime(val) {
    if (!val) return '';
    return String(val).replace('T', ' ').slice(0, 16);
  }

  function goMall() {
    sheep.$router.go('/pages/index/index', {}, { redirect: true });
  }
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  .claim-page {
    padding: var(--v2-space-md);
  }

  .gift-card {
    display: flex;
    padding: var(--v2-space-md);
    background: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-lg);

    .gift-img {
      width: 176rpx;
      height: 176rpx;
      border-radius: var(--v2-radius-md);
      flex: none;
      background: var(--v2-bg-subtle);
    }

    .gift-info {
      margin-left: var(--v2-space-sm);
      flex: 1;
    }

    .gift-name {
      font-size: 32rpx;
      font-weight: 600;
      line-height: 1.4;
    }

    .gift-meta,
    .gift-sender,
    .gift-price {
      margin-top: 8rpx;
      font-size: 24rpx;
      color: var(--v2-text-secondary);
    }

    .blessing {
      margin-top: 14rpx;
      padding: 12rpx 16rpx;
      border-radius: var(--v2-radius-sm);
      background: var(--v2-bg-olive-tint);
      color: var(--v2-brand-olive-dark);
      font-size: 26rpx;
      line-height: 1.5;
    }
  }

  .adult-tip {
    margin-top: var(--v2-space-sm);
    padding: 18rpx 22rpx;
    background: var(--v2-bg-subtle);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-md);
    display: flex;
    align-items: flex-start;
    gap: 12rpx;

    .adult-tip-badge {
      flex: none;
      font-size: 20rpx;
      color: var(--v2-status-warning);
      border: 1rpx solid var(--v2-status-warning);
      border-radius: var(--v2-radius-pill);
      padding: 2rpx 12rpx;
      margin-top: 2rpx;
    }

    .adult-tip-text {
      font-size: 24rpx;
      line-height: 1.5;
      color: var(--v2-text-secondary);
    }
  }

  .form-card,
  .done-card {
    margin-top: var(--v2-space-md);
    padding: var(--v2-space-md);
    background: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-lg);
  }

  .card-title {
    font-size: 32rpx;
    font-weight: 600;
    margin-bottom: 16rpx;
  }

  .expire-tip {
    font-size: 24rpx;
    line-height: 1.5;
    color: var(--v2-status-warning);
    margin-bottom: 20rpx;
  }

  .login-guide {
    padding: 20rpx;
    margin-bottom: 24rpx;
    border-radius: var(--v2-radius-md);
    background: var(--v2-bg-olive-tint);

    .login-guide-text {
      font-size: 24rpx;
      line-height: 1.5;
      color: var(--v2-text-body);
    }

    .login-guide-btn {
      margin-top: 16rpx;
      width: 100%;
    }
  }

  .field-group {
    margin-bottom: 20rpx;
  }

  .field-label {
    display: block;
    font-size: 24rpx;
    color: var(--v2-text-secondary);
    margin-bottom: 8rpx;
  }

  .input {
    height: var(--v2-touch-min);
    line-height: var(--v2-touch-min);
    padding: 0 22rpx;
    background: var(--v2-bg-page);
    border: 2rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-md);
    font-size: 28rpx;
    color: var(--v2-text-primary);
  }

  .input-error {
    border-color: var(--v2-status-danger);
  }

  .error-msg {
    display: block;
    margin-top: 6rpx;
    font-size: 22rpx;
    color: var(--v2-status-danger);
  }

  .submit-btn {
    width: 100%;
    margin-top: 16rpx;
  }

  .privacy-note {
    margin-top: 16rpx;
    font-size: 22rpx;
    line-height: 1.5;
    color: var(--v2-text-muted);
    text-align: center;
  }

  .status-pill {
    display: inline-block;
    font-size: 22rpx;
    padding: 6rpx 18rpx;
    border-radius: var(--v2-radius-pill);
    margin-bottom: 14rpx;
  }

  .status-success {
    background: var(--v2-bg-olive-tint);
    color: var(--v2-status-success);
  }

  .status-warn {
    background: var(--v2-bg-subtle);
    color: var(--v2-status-warning);
  }

  .done-row {
    font-size: 26rpx;
    color: var(--v2-text-body);
    margin-top: 10rpx;
  }

  .done-sub {
    margin-top: 12rpx;
    font-size: 24rpx;
    line-height: 1.6;
    color: var(--v2-text-secondary);
  }

  .logistics-box {
    margin-top: 24rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid var(--v2-border-subtle);

    .logistics-title {
      font-size: 26rpx;
      font-weight: 600;
      color: var(--v2-text-primary);
      margin-bottom: 10rpx;
    }

    .track-item {
      padding: 12rpx 0;
      border-bottom: 1rpx dashed var(--v2-border-subtle);

      .track-content {
        font-size: 24rpx;
        color: var(--v2-text-body);
      }

      .track-time {
        font-size: 22rpx;
        color: var(--v2-text-muted);
        margin-top: 4rpx;
      }
    }
  }

  .action-btn {
    width: 100%;
    margin-top: 28rpx;
  }
</style>
