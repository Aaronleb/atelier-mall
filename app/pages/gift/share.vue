<template>
  <s-layout title="送给好友">
    <view class="v2-page share-page">
      <s-state-view
        v-if="state.loading"
        status="loading"
        title="正在加载礼赠订单"
        full-height
      />
      <s-state-view
        v-else-if="state.forbidden"
        status="forbidden"
        title="无权查看该礼赠订单"
        description="仅送礼人与对应收礼人可查看本笔礼物状态"
        action-text="返回首页"
        full-height
        @action="goHome"
      />
      <s-state-view
        v-else-if="state.error"
        status="error"
        title="礼赠信息加载失败"
        :description="state.error"
        action-text="重新加载"
        full-height
        @retry="loadData"
      />
      <view v-else>
        <!-- 顶部状态概览（送礼人视角） -->
        <view class="wish-card">
          <view class="status-row">
            <text class="card-title v2-heading">{{ headline }}</text>
            <text class="status-tag">{{ state.detail?.giftStatusName || statusLabel(state.info.giftStatus) }}</text>
          </view>
          <view class="sub-text">
            <text v-if="state.info.shareable">
              把祝福和专属链接发给好友，单笔订单唯一绑定，不会暴露您的其他订单与账户信息。
            </text>
            <text v-else-if="!state.info.payStatus">
              当前礼赠订单尚未完成支付，支付成功后方可生成有效分享链接。
            </text>
            <text v-else>
              当前礼物状态已更新为「{{ state.detail?.giftStatusName || statusLabel(state.info.giftStatus) }}」，原分享入口已自动同步最新状态。
            </text>
          </view>
          <view v-if="state.info.expireTime && state.info.giftStatus === 'UNCLAIMED'" class="expire-note">
            领取有效期至 {{ formatDateTime(state.info.expireTime) }}（超时未领将自动取消并原路退款）
          </view>
        </view>

        <!-- 祝福语卡片 -->
        <view class="blessing-box">
          <view class="blessing-label">赠言寄语</view>
          <view class="blessing-text">“{{ state.info.giftMessage || '一份心意，请查收' }}”</view>
        </view>

        <!-- 分享操作区（仅已支付且待领取时开放） -->
        <view v-if="state.info.shareable && state.link" class="action-card">
          <view class="link-box">{{ state.link }}</view>
          <button class="v2-btn-primary full-btn" @tap="onCopy">复制专属分享链接</button>
          <button class="v2-btn-secondary full-btn ss-m-t-16" @tap="onPreview">预览收礼页面</button>
        </view>

        <!-- 送礼人视角进度详情（收礼人隐私脱敏） -->
        <view v-if="state.detail" class="progress-card">
          <view class="section-title v2-heading">礼赠履约进度（送礼人视角）</view>
          <view class="info-row">
            <text class="label">订单流水号</text>
            <text class="val">{{ state.detail.orderNo }}</text>
          </view>
          <view class="info-row">
            <text class="label">实付金额</text>
            <text class="val">¥{{ formatPrice(state.detail.payPrice) }}</text>
          </view>
          <view class="info-row">
            <text class="label">支付状态</text>
            <text class="val">{{ state.detail.payStatus ? '已支付' : '未支付' }}</text>
          </view>
          <view v-if="state.detail.receiverName" class="info-row">
            <text class="label">收礼人（脱敏）</text>
            <text class="val">{{ state.detail.receiverName }} {{ state.detail.receiverMobile || '' }}</text>
          </view>
          <view v-if="state.detail.logisticsNo" class="info-row">
            <text class="label">发货物流单号</text>
            <text class="val">{{ state.detail.logisticsNo }}</text>
          </view>
          <view v-if="state.detail.refundPrice > 0" class="info-row">
            <text class="label">退款金额</text>
            <text class="val">¥{{ formatPrice(state.detail.refundPrice) }}</text>
          </view>
          <view class="info-row">
            <text class="label">礼赠积分状态</text>
            <text class="val">{{ pointStatusLabel(state.detail.pointGrantStatus) }}</text>
          </view>
        </view>

        <view class="adult-note">
          酒类商品仅向年满 18 周岁的成年人提供，请勿向未成年人赠送酒类礼品。
        </view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { computed, reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import GiftApi from '@/sheep/api/trade/gift';

  const GIFT_STATUS_LABELS = {
    UNPAID: '待支付',
    UNCLAIMED: '待领取',
    CLAIMED: '已领取',
    EXPIRED: '已超时',
    CANCELED: '已取消',
    REFUNDED: '已退款',
  };

  const POINT_STATUS_LABELS = {
    NONE: '暂无',
    PENDING_CONFIRM: '待规则确认（暂不发放）',
    GRANTED: '已发放',
    REVERSED: '已随退款扣回',
  };

  const state = reactive({
    loading: true,
    forbidden: false,
    error: '',
    orderId: '',
    info: {},
    detail: null,
    link: '',
  });

  const headline = computed(() => {
    if (!state.info.payStatus) return '礼赠订单待支付';
    if (state.info.giftStatus === 'UNCLAIMED') return '礼物已准备好';
    if (state.info.giftStatus === 'CLAIMED') return '好友已领取礼物';
    return '礼物状态已更新';
  });

  onLoad(async (options) => {
    state.orderId = options?.orderId || '';
    if (!state.orderId) {
      state.loading = false;
      state.error = '缺少礼赠订单编号';
      return;
    }
    await loadData();
  });

  async function loadData() {
    state.loading = true;
    state.forbidden = false;
    state.error = '';

    const [shareRes, detailRes] = await Promise.all([
      GiftApi.getGiftShareInfo(state.orderId),
      GiftApi.getGiftDetailByRole({ orderId: state.orderId }),
    ]);
    state.loading = false;

    if (detailRes.code === 1011024004) {
      state.forbidden = true;
      return;
    }
    if (shareRes.code !== 0) {
      state.error = shareRes.msg || '获取礼赠分享信息失败';
      return;
    }
    state.info = shareRes.data || {};
    state.detail = detailRes.code === 0 ? detailRes.data : null;
    state.link = state.info.shareable ? buildLink(state.info.token) : '';
  }

  function buildLink(token) {
    if (!token) return '';
    // #ifdef H5
    return `${window.location.origin}/pages/gift/claim?token=${token}`;
    // #endif
    // #ifndef H5
    return `/pages/gift/claim?token=${token}`;
    // #endif
  }

  function onCopy() {
    if (!state.link) {
      sheep.$helper.toast('当前不可分享该礼物链接');
      return;
    }
    uni.setClipboardData({
      data: state.link,
      success: () => sheep.$helper.toast('已复制，去微信粘贴给好友吧'),
    });
  }

  function onPreview() {
    if (!state.info.token) return;
    sheep.$router.go('/pages/gift/claim', { token: state.info.token });
  }

  function goHome() {
    sheep.$router.go('/pages/index/index', {}, { redirect: true });
  }

  function statusLabel(code) {
    return GIFT_STATUS_LABELS[code] || '未知状态';
  }

  function pointStatusLabel(code) {
    return POINT_STATUS_LABELS[code] || '暂无';
  }

  function formatPrice(cent) {
    return (Number(cent || 0) / 100).toFixed(2);
  }

  function formatDateTime(val) {
    if (!val) return '';
    return String(val).replace('T', ' ').slice(0, 16);
  }
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  .share-page {
    padding: var(--v2-space-md);
  }

  .wish-card,
  .action-card,
  .progress-card {
    padding: var(--v2-space-md);
    background: var(--v2-bg-card);
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-lg);
    margin-bottom: var(--v2-space-sm);
  }

  .status-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .card-title {
    font-size: 34rpx;
    font-weight: 600;
  }

  .status-tag {
    font-size: 22rpx;
    padding: 6rpx 18rpx;
    border-radius: var(--v2-radius-pill);
    background: var(--v2-bg-olive-tint);
    color: var(--v2-brand-olive-dark);
  }

  .sub-text {
    margin-top: 14rpx;
    font-size: 26rpx;
    line-height: 1.6;
    color: var(--v2-text-secondary);
  }

  .expire-note {
    margin-top: 14rpx;
    font-size: 24rpx;
    color: var(--v2-status-warning);
  }

  .blessing-box {
    padding: 32rpx var(--v2-space-md);
    border-radius: var(--v2-radius-lg);
    background: var(--v2-brand-olive-dark);
    color: var(--v2-text-inverse);
    margin-bottom: var(--v2-space-sm);

    .blessing-label {
      font-size: 22rpx;
      opacity: 0.75;
      margin-bottom: 10rpx;
    }

    .blessing-text {
      font-size: 30rpx;
      line-height: 1.6;
    }
  }

  .link-box {
    padding: 20rpx;
    border-radius: var(--v2-radius-md);
    background: var(--v2-bg-page);
    font-size: 24rpx;
    color: var(--v2-text-secondary);
    word-break: break-all;
    margin-bottom: 24rpx;
  }

  .full-btn {
    width: 100%;
  }

  .section-title {
    font-size: 30rpx;
    font-weight: 600;
    margin-bottom: 16rpx;
  }

  .info-row {
    display: flex;
    justify-content: space-between;
    padding: 12rpx 0;
    border-bottom: 1rpx solid var(--v2-border-subtle);
    font-size: 26rpx;

    &:last-child {
      border-bottom: none;
    }

    .label {
      color: var(--v2-text-secondary);
    }

    .val {
      color: var(--v2-text-primary);
      text-align: right;
    }
  }

  .adult-note {
    margin-top: 16rpx;
    font-size: 22rpx;
    line-height: 1.6;
    color: var(--v2-text-muted);
    text-align: center;
  }
</style>
