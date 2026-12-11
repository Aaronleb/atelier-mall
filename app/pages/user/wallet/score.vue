<!-- 我的积分（V2 · FR-042 & FR-050） -->
<template>
  <view class="v2-page points-apple-page">
    <s-layout
      class="wallet-wrap v2-page"
      title="我的积分"
      navbar="inner"
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
    >
    <!-- 未登录态 -->
    <s-state-view
      v-if="!isLogin"
      status="unauth"
      title="登录后查看我的积分"
      description="登录杯间酒里会员后，可查看当前可用积分、收支明细及抵扣规则"
      action-text="立即登录"
      full-height
      @login="onGoLogin"
    />

    <template v-else>
      <!-- 顶部余额卡片（米白+橄榄绿品牌视觉） -->
      <view
        class="v2-score-header"
        :style="[
          {
            marginTop: '-' + Number(statusBarHeight + 88) + 'rpx',
            paddingTop: Number(statusBarHeight + 108) + 'rpx',
          },
        ]"
      >
        <view class="header-top ss-flex ss-row-between ss-col-center">
          <text class="header-label">当前可用积分</text>
          <view class="rule-entry" @tap="openRulePopup">
            <text class="rule-entry-text">积分规则说明</text>
            <text class="cicon-help-o rule-entry-icon" />
          </view>
        </view>
        <view class="score-num v2-heading">{{ userPoint }}</view>
        <view class="score-rate-tip">
          约可抵扣 ¥{{ estimatedYuan }}（1 积分 = {{ rateInfo.pointToYuanText }} 元，100 积分 = {{ rateInfo.hundredYuanText }} 元）
        </view>
      </view>

      <!-- 筛选与收支分类 -->
      <su-sticky :customNavHeight="sys_navBar">
        <view class="filter-bar ss-flex ss-col-center ss-row-between">
          <uni-datetime-picker
            v-model="state.date"
            type="daterange"
            @change="onChangeTime"
            :end="state.today"
          >
            <button class="ss-reset-button date-btn">
              <text>{{ dateFilterText }}</text>
              <text class="cicon-drop-down ss-seldate-icon" />
            </button>
          </uni-datetime-picker>
          <text class="filter-hint">仅展示本人有效积分流水</text>
        </view>
        <su-tabs
          :list="tabMaps"
          @change="onChangeTab"
          :scrollable="false"
          :current="state.currentTab"
          :activeStyle="{ color: '#1d1d1f', fontWeight: 600 }"
          :inactiveStyle="{ color: '#6e6e73' }"
          lineColor="#263b32"
        />
      </su-sticky>

      <!-- 列表与统一状态视图 -->
      <view class="list-container">
        <s-state-view
          v-if="state.viewStatus === 'loading'"
          status="loading"
          title="正在加载积分流水..."
        />
        <s-state-view
          v-else-if="state.viewStatus === 'error'"
          status="error"
          title="积分明细加载失败"
          :description="state.errorMsg || '请检查网络后重试'"
          action-text="重新加载"
          @retry="onRetry"
        />
        <s-state-view
          v-else-if="state.pagination.total === 0"
          status="empty"
          title="暂无积分变动记录"
          description="完成下单或指定会员行为后，积分变动将实时展示在这里"
          action-text="查看积分规则"
          @action="openRulePopup"
        />
        <view v-else class="record-list">
          <view
            class="record-card ss-flex ss-col-center ss-row-between"
            v-for="item in state.pagination.list"
            :key="item.id"
          >
            <view class="record-left ss-flex-col">
              <text class="record-title">{{ item.title }}</text>
              <text v-if="item.description" class="record-desc">{{ item.description }}</text>
              <text class="record-time">
                {{ sheep.$helper.timeFormat(item.createTime, 'yyyy-mm-dd hh:MM:ss') }}
              </text>
            </view>
            <view class="record-right ss-flex-col ss-col-bottom">
              <text :class="item.point > 0 ? 'point-add' : 'point-minus'">
                {{ item.point > 0 ? '+' + item.point : item.point }}
              </text>
              <text v-if="item.totalPoint !== undefined && item.totalPoint !== null" class="point-balance">
                余额 {{ item.totalPoint }}
              </text>
            </view>
          </view>
        </view>
      </view>

      <uni-load-more
        v-if="state.viewStatus === 'ready' && state.pagination.total > 0"
        :status="state.loadStatus"
        :content-text="{ contentdown: '上拉加载更多' }"
        @tap="onLoadMore"
      />
    </template>

    <!-- 积分规则说明弹窗（FR-042） -->
    <su-popup :show="state.showRulePopup" type="bottom" round="24" @close="state.showRulePopup = false">
      <view class="rule-popup">
        <view class="rule-popup-header ss-flex ss-row-between ss-col-center">
          <text class="rule-popup-title v2-heading">杯间酒里 · 积分规则说明</text>
          <text class="rule-popup-close" @tap="state.showRulePopup = false">关闭</text>
        </view>
        <view class="rule-section">
          <text class="rule-item-title">1. 抵扣比例</text>
          <text class="rule-item-desc">
            当前积分抵扣标准为 1 积分 = {{ rateInfo.pointToYuanText }} 元（100 积分 = {{ rateInfo.hundredYuanText }} 元）。
          </text>
        </view>
        <view class="rule-section">
          <text class="rule-item-title">2. 使用门槛与上限</text>
          <text class="rule-item-desc">
            单笔最低使用 {{ rateInfo.minUsePoint }} 积分，最高抵扣订单应付金额的 {{ rateInfo.maxDeductPercent }}%，结算时由会员自主勾选，不强制抵扣。
          </text>
        </view>
        <view class="rule-section">
          <text class="rule-item-title">3. 取消与退款冲正</text>
          <text class="rule-item-desc">
            订单取消或退款时，本单抵扣使用的积分与本单获得的奖励积分分别计算并记录流水；部分退款按退款金额比例冲正。
          </text>
        </view>
      </view>
    </su-popup>
    </s-layout>
  </view>
</template>

<script setup>
import sheep from '@/sheep';
import { onLoad, onReachBottom } from '@dcloudio/uni-app';
import { computed, reactive } from 'vue';
import { concat } from '@/sheep/helper/lodash';
import dayjs from 'dayjs';
import PointApi from '@/sheep/api/member/point';
import request from '@/sheep/request';
import { resetPagination } from '@/sheep/helper/utils';

const statusBarHeight = sheep.$platform.device.statusBarHeight * 2;
const userStore = sheep.$store('user');
const isLogin = computed(() => userStore.isLogin);
const userInfo = computed(() => userStore.userInfo || {});
const userPoint = computed(() => Number(userInfo.value.point || 0));
const sys_navBar = sheep.$platform.navbar;

const state = reactive({
  currentTab: 0,
  viewStatus: 'loading', // loading | ready | error
  errorMsg: '',
  showRulePopup: false,
  pointToCent: 10,
  minUsePoint: 10,
  maxDeductPercent: 50,
  pagination: {
    list: [],
    total: 0,
    pageSize: 10,
    pageNo: 1,
  },
  loadStatus: '',
  date: [],
  today: '',
});

const tabMaps = [
  { name: '全部', value: 'all' },
  { name: '收入', value: 'true' },
  { name: '支出', value: 'false' },
];

const rateInfo = computed(() => ({
  pointToYuanText: (state.pointToCent / 100).toFixed(1),
  hundredYuanText: ((state.pointToCent * 100) / 100).toFixed(0),
  minUsePoint: state.minUsePoint,
  maxDeductPercent: state.maxDeductPercent,
}));

const estimatedYuan = computed(() => ((userPoint.value * state.pointToCent) / 100).toFixed(2));

const dateFilterText = computed(() => {
  if (!state.date.length) return '选择日期';
  return state.date[0] === state.date[1] ? state.date[0] : state.date.join(' ~ ');
});

async function loadPublicPointRule() {
  try {
    const res = await request({
      url: '/member/rule-config/public-list',
      method: 'GET',
      custom: { showLoading: false, showError: false },
    });
    if (res && res.code === 0 && Array.isArray(res.data)) {
      const deductRule = res.data.find((r) => r.ruleKey === 'oq008.point.deduct_rate');
      if (deductRule && deductRule.ruleValueJson) {
        const parsed = JSON.parse(deductRule.ruleValueJson);
        if (parsed.pointToCent) state.pointToCent = Number(parsed.pointToCent);
        if (parsed.minUsePoint) state.minUsePoint = Number(parsed.minUsePoint);
        if (parsed.maxDeductPercent) state.maxDeductPercent = Number(parsed.maxDeductPercent);
      }
    }
  } catch (e) {
    // 规则配置加载失败时保持已确认的 1 积分 = 0.1 元默认说明
  }
}

async function getLogList() {
  if (!isLogin.value) return;
  if (state.pagination.pageNo === 1) {
    state.viewStatus = 'loading';
    state.errorMsg = '';
  }
  state.loadStatus = 'loading';
  try {
    const { code, data, msg } = await PointApi.getPointRecordPage({
      pageNo: state.pagination.pageNo,
      pageSize: state.pagination.pageSize,
      addStatus: state.currentTab > 0 ? tabMaps[state.currentTab].value : undefined,
      'createTime[0]': state.date[0] + ' 00:00:00',
      'createTime[1]': state.date[1] + ' 23:59:59',
    });
    if (code !== 0) {
      state.viewStatus = 'error';
      state.errorMsg = msg || '积分明细加载失败，请稍后重试';
      return;
    }
    const list = (data && data.list) || [];
    state.pagination.list = state.pagination.pageNo === 1 ? list : concat(state.pagination.list, list);
    state.pagination.total = (data && data.total) || 0;
    state.viewStatus = 'ready';
    state.loadStatus = state.pagination.list.length < state.pagination.total ? 'more' : 'noMore';
  } catch (err) {
    state.viewStatus = 'error';
    state.errorMsg = '网络请求异常，请点击重新加载';
  }
}

onLoad(() => {
  state.today = dayjs().format('YYYY-MM-DD');
  const thirtyDaysAgo = dayjs().subtract(30, 'day').format('YYYY-MM-DD');
  state.date = [thirtyDaysAgo, state.today];
  loadPublicPointRule();
  if (isLogin.value) {
    userStore.updateUserData && userStore.updateUserData();
    getLogList();
  }
});

function onChangeTab(e) {
  state.currentTab = e.index;
  resetPagination(state.pagination);
  getLogList();
}

function onChangeTime(e) {
  state.date[0] = e[0];
  state.date[1] = e[e.length - 1];
  resetPagination(state.pagination);
  getLogList();
}

function onRetry() {
  resetPagination(state.pagination);
  getLogList();
}

function openRulePopup() {
  state.showRulePopup = true;
}

function onGoLogin() {
  sheep.$router.go('/pages/index/login');
}

function onLoadMore() {
  if (state.loadStatus === 'noMore' || state.loadStatus === 'loading') {
    return;
  }
  state.pagination.pageNo++;
  getLogList();
}

onReachBottom(() => {
  onLoadMore();
});
</script>

<style lang="scss" scoped>
@import '@/sheep/scss/theme/_v2-tokens.scss';

/* Apple-inspired points skin; data loading and filters are unchanged. */
.points-apple-page {
  --v2-bg-page: #f5f5f7;
  --v2-bg-card: #ffffff;
  --v2-bg-subtle: #f5f5f7;
  --v2-bg-olive-tint: #f5f5f7;
  --v2-text-primary: #1d1d1f;
  --v2-text-body: #1d1d1f;
  --v2-text-secondary: #6e6e73;
  --v2-text-muted: #6e6e73;
  --v2-text-faint: #86868b;
  --v2-text-inverse: #1d1d1f;
  --v2-text-on-dark: #ffffff;
  --v2-brand-forest: #263b32;
  --v2-brand-olive: #263b32;
  --v2-brand-olive-dark: #263b32;
  --v2-brand-brass: #86868b;
  --v2-border-subtle: rgba(0, 0, 0, 0.06);
  --v2-font-serif: var(--v2-font-sans);
  --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

  background: #f5f5f7;
  color: #1d1d1f;
  letter-spacing: 0;
}

.points-apple-page :deep(.page-app) {
  background-color: #f5f5f7 !important;
}

.points-apple-page :deep(.ui-navbar-box .ui-bar) {
  color: #1d1d1f !important;
}

.points-apple-page :deep(.ui-navbar-box .icon-box) {
  border: 1rpx solid rgba(0, 0, 0, 0.05);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  backdrop-filter: saturate(180%) blur(20px);
}

.v2-score-header {
  width: 100%;
  padding: 0 36rpx 44rpx;
  box-sizing: border-box;
  background: #f5f5f7;
  color: #1d1d1f;

  .header-label {
    color: #6e6e73;
    font-size: 26rpx;
  }

  .rule-entry {
    display: inline-flex;
    align-items: center;
    min-height: 64rpx;
    padding: 0 20rpx;
    box-sizing: border-box;
    border-radius: 999rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
    color: #1d1d1f;
    font-size: 22rpx;

    .rule-entry-icon {
      margin-left: 8rpx;
      color: #6e6e73;
      font-size: 26rpx;
    }
  }

  .score-num {
    margin-top: 24rpx;
    color: #1d1d1f;
    font-family: var(--v2-font-num);
    font-size: 80rpx;
    font-weight: 600;
    font-variant-numeric: tabular-nums;
    letter-spacing: -2rpx;
    line-height: 1.1;
  }

  .score-rate-tip {
    margin-top: 18rpx;
    color: #6e6e73;
    font-size: 23rpx;
    line-height: 1.55;
  }
}

.filter-bar {
  padding: 18rpx 28rpx;
  background-color: #f5f5f7;

  .date-btn {
    min-height: 64rpx;
    padding: 0 24rpx;
    border: 0;
    border-radius: 999rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
    color: #1d1d1f;
    font-size: 23rpx;
    line-height: 64rpx;

    &::after {
      border: 0;
    }

    .ss-seldate-icon {
      margin-left: 8rpx;
      color: #86868b;
      font-size: 26rpx;
    }
  }

  .filter-hint {
    color: #86868b;
    font-size: 21rpx;
  }
}

.list-container {
  padding: 20rpx 24rpx 40rpx;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.record-card {
  padding: 28rpx;
  border: 0;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: var(--v2-shadow-card);

  .record-left {
    flex: 1;
    min-width: 0;
    padding-right: 20rpx;
  }

  .record-title {
    color: #1d1d1f;
    font-size: 28rpx;
    font-weight: 600;
    line-height: 1.4;
  }

  .record-desc {
    margin-top: 8rpx;
    color: #6e6e73;
    font-size: 24rpx;
    line-height: 1.45;
  }

  .record-time {
    margin-top: 10rpx;
    color: #86868b;
    font-size: 22rpx;
  }

  .point-add,
  .point-minus {
    font-family: var(--v2-font-num);
    font-size: 34rpx;
    font-weight: 600;
    font-variant-numeric: tabular-nums;
  }

  .point-add {
    color: #263b32;
  }

  .point-minus {
    color: #1d1d1f;
  }

  .point-balance {
    margin-top: 8rpx;
    color: #86868b;
    font-size: 22rpx;
  }
}

.rule-popup {
  padding: 36rpx 32rpx 56rpx;
  background: #ffffff;

  .rule-popup-header {
    padding-bottom: 24rpx;
    border-bottom: 1rpx solid rgba(0, 0, 0, 0.06);
  }

  .rule-popup-title {
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-size: 32rpx;
    font-weight: 600;
    letter-spacing: 0;
  }

  .rule-popup-close {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 88rpx;
    min-height: 64rpx;
    border-radius: 999rpx;
    background: #f5f5f7;
    color: #263b32;
    font-size: 24rpx;
  }

  .rule-section {
    display: flex;
    flex-direction: column;
    gap: 10rpx;
    margin-top: 20rpx;
    padding: 24rpx;
    border-radius: 20rpx;
    background: #f5f5f7;
  }

  .rule-item-title {
    color: #1d1d1f;
    font-size: 28rpx;
    font-weight: 600;
  }

  .rule-item-desc {
    color: #6e6e73;
    font-size: 25rpx;
    line-height: 1.6;
  }
}

@media (max-width: 340px) {
  .v2-score-header {
    padding-right: 28rpx;
    padding-left: 28rpx;
  }

  .filter-hint {
    display: none;
  }

  .rule-popup {
    padding-right: 24rpx;
    padding-left: 24rpx;
  }

  .rule-popup-title {
    max-width: 400rpx;
    font-size: 29rpx;
  }
}
</style>
