<template>
  <view class="v2-page goods-list-apple-page">
    <s-layout
      navbar="normal"
      :leftWidth="0"
      :rightWidth="0"
      tools="search"
      :defaultSearch="state.keyword"
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
      @search="onSearch"
    >
    <!-- 筛选 -->
    <su-sticky bgColor="#fff">
      <view class="ss-flex">
        <view class="ss-flex-1">
          <su-tabs
            :list="state.tabList"
            :scrollable="false"
            :activeStyle="{ color: '#1d1d1f', fontWeight: 600 }"
            :inactiveStyle="{ color: '#6e6e73' }"
            lineColor="#263b32"
            @change="onTabsChange"
            :current="state.currentTab"
          />
        </view>
        <view class="list-icon" @tap="state.iconStatus = !state.iconStatus">
          <text v-if="state.iconStatus" class="sicon-goods-list" />
          <text v-else class="sicon-goods-card" />
        </view>
      </view>
      <!-- V2 酒类风味/产区快捷筛选栏 -->
      <view class="v2-filter-bar ss-flex ss-col-center ss-p-x-20 ss-p-b-16">
        <scroll-view scroll-x class="v2-filter-scroll">
          <view class="ss-flex ss-col-center">
            <view
              v-for="flavor in FLAVOR_OPTIONS"
              :key="flavor"
              class="v2-filter-chip"
              :class="{ 'v2-filter-chip--active': state.flavor === flavor }"
              @tap="onSelectFlavor(flavor)"
            >
              {{ flavor }}
            </view>
            <view
              v-for="origin in ORIGIN_OPTIONS"
              :key="origin"
              class="v2-filter-chip"
              :class="{ 'v2-filter-chip--active': state.origin === origin }"
              @tap="onSelectOrigin(origin)"
            >
              {{ origin }}
            </view>
            <view
              v-if="state.flavor || state.origin || state.keyword"
              class="v2-filter-chip v2-filter-chip--clear"
              @tap="onResetFilters"
            >
              清空筛选
            </view>
          </view>
        </scroll-view>
      </view>
    </su-sticky>

    <!-- 弹窗 -->
    <su-popup
      :show="state.showFilter"
      type="top"
      round="10"
      :space="sys_navBar + 38"
      backgroundColor="#F6F6F6"
      :zIndex="10"
      @close="state.showFilter = false"
    >
      <view class="filter-list-box">
        <view
          class="filter-item"
          v-for="(item, index) in state.tabList[state.currentTab].list"
          :key="item.value"
          :class="[{ 'filter-item-active': index === state.curFilter }]"
          @tap="onFilterItem(index)"
        >
          {{ item.label }}
        </view>
      </view>
    </su-popup>

    <!-- 情况一：单列布局 -->
    <view v-if="state.iconStatus && state.pagination.total > 0" class="goods-list ss-m-t-20">
      <view
        class="ss-p-l-20 ss-p-r-20 ss-m-b-20"
        v-for="item in state.pagination.list"
        :key="item.id"
      >
        <s-goods-column
          class=""
          size="lg"
          :data="item"
          :topRadius="10"
          :bottomRadius="10"
          @click="sheep.$router.go('/pages/goods/index', { id: item.id })"
        />
      </view>
    </view>
    <!-- 情况二：双列布局 -->
    <view
      v-if="!state.iconStatus && state.pagination.total > 0"
      class="ss-flex ss-flex-wrap ss-p-x-20 ss-m-t-20 ss-col-top"
    >
      <view class="goods-list-box">
        <view class="left-list" v-for="item in state.leftGoodsList" :key="item.id">
          <s-goods-column
            class="goods-md-box"
            size="md"
            :data="item"
            :topRadius="10"
            :bottomRadius="10"
            @click="sheep.$router.go('/pages/goods/index', { id: item.id })"
            @getHeight="mountMasonry($event, 'left')"
          >
            <template v-slot:cart>
              <button class="ss-reset-button cart-btn" />
            </template>
          </s-goods-column>
        </view>
      </view>
      <view class="goods-list-box">
        <view class="right-list" v-for="item in state.rightGoodsList" :key="item.id">
          <s-goods-column
            class="goods-md-box"
            size="md"
            :topRadius="10"
            :bottomRadius="10"
            :data="item"
            @click="sheep.$router.go('/pages/goods/index', { id: item.id })"
            @getHeight="mountMasonry($event, 'right')"
          >
            <template v-slot:cart>
              <button class="ss-reset-button cart-btn" />
            </template>
          </s-goods-column>
        </view>
      </view>
    </view>
    <!-- V2：加载失败时保留已加载商品并支持重试 -->
    <view v-if="state.loadError" class="v2-load-error ss-flex ss-row-center ss-col-center ss-p-y-24">
      <text class="v2-load-error-text">本页加载失败，已保留已加载商品</text>
      <button class="ss-reset-button v2-retry-btn ss-m-l-16" @tap="onRetryLoad">重试</button>
    </view>
    <uni-load-more
      v-else-if="state.pagination.total > 0"
      :status="state.loadStatus"
      :content-text="{
        contentdown: '上拉加载更多',
        contentnomore: '没有更多商品了',
      }"
      @tap="loadMore"
    />
    <s-empty
      v-if="!state.loadError && !state.isLoading && state.pagination.total === 0"
      icon="/static/soldout-empty.png"
      text="暂无符合条件的商品"
    />
    </s-layout>
  </view>
</template>

<script setup>
  import { reactive, ref } from 'vue';
  import { onLoad, onReachBottom } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import { concat } from '@/sheep/helper/lodash';
  import { resetPagination } from '@/sheep/helper/utils';
  import SpuApi from '@/sheep/api/product/spu';
  import OrderApi from '@/sheep/api/trade/order';
  import { appendSettlementProduct } from '@/sheep/hooks/useGoods';

  const sys_navBar = sheep.$platform.navbar;
  const emits = defineEmits(['close', 'change']);
  const FLAVOR_OPTIONS = ['果香', '花香', '木质', '清爽', '干型'];
  const ORIGIN_OPTIONS = ['波尔多', '勃艮第', '宁夏', '苏格兰'];
  const loadedIdSet = new Set();

  const state = reactive({
    pagination: {
      list: [],
      total: 0,
      pageNo: 1,
      pageSize: 6,
    },
    currentSort: undefined,
    currentOrder: undefined,
    currentTab: 0, // 当前选中的 tab
    curFilter: 0, // 当前选中的 list 筛选项
    showFilter: false,
    iconStatus: false, // 默认两列 V2 卡片：true - 单列布局；false - 双列布局
    keyword: '',
    categoryId: 0,
    flavor: '',
    origin: '',
    isLoading: false,
    loadError: false,
    tabList: [
      {
        name: '综合推荐',
        list: [
          {
            label: '综合推荐',
          },
          {
            label: '价格升序',
            sort: 'price',
            order: true,
          },
          {
            label: '价格降序',
            sort: 'price',
            order: false,
          },
        ],
      },
      {
        name: '销量',
        sort: 'salesCount',
        order: false,
      },
      {
        name: '新品优先',
        sort: 'createTime',
        order: false,
      },
    ],
    loadStatus: '',
    leftGoodsList: [], // 双列布局 - 左侧商品
    rightGoodsList: [], // 双列布局 - 右侧商品
  });

  // 加载瀑布流
  let count = 0;
  let leftHeight = 0;
  let rightHeight = 0;

  // 处理双列布局 leftGoodsList + rightGoodsList
  function mountMasonry(height = 0, where = 'left') {
    if (where === 'left') {
      leftHeight += height;
    } else {
      rightHeight += height;
    }
    if (!state.pagination.list[count]) {
      return;
    }

    if (leftHeight <= rightHeight) {
      state.leftGoodsList.push(state.pagination.list[count]);
    } else {
      state.rightGoodsList.push(state.pagination.list[count]);
    }
    count++;
  }

  // 清空列表
  function emptyList() {
    resetPagination(state.pagination);
    loadedIdSet.clear();
    state.leftGoodsList = [];
    state.rightGoodsList = [];
    state.loadError = false;
    count = 0;
    leftHeight = 0;
    rightHeight = 0;
  }

  function onSelectFlavor(flavor) {
    state.flavor = state.flavor === flavor ? '' : flavor;
    emptyList();
    getList();
  }

  function onSelectOrigin(origin) {
    state.origin = state.origin === origin ? '' : origin;
    emptyList();
    getList();
  }

  function onResetFilters() {
    state.flavor = '';
    state.origin = '';
    state.keyword = '';
    emptyList();
    getList();
  }

  function onRetryLoad() {
    state.loadError = false;
    getList();
  }

  // 搜索
  function onSearch(e) {
    state.keyword = e;
    emptyList();
    getList(state.currentSort, state.currentOrder);
  }

  // 点击
  function onTabsChange(e) {
    // 如果点击的是【综合推荐】，则直接展开或者收起筛选项
    if (state.tabList[e.index].list) {
      state.currentTab = e.index;
      state.showFilter = !state.showFilter;
      return;
    }
    state.showFilter = false;

    // 如果点击的是【销量】或者【新品优先】，则直接切换 tab
    if (e.index === state.currentTab) {
      return;
    }

    state.currentTab = e.index;
    state.currentSort = e.sort;
    state.currentOrder = e.order;
    emptyList();
    getList(e.sort, e.order);
  }

  // 点击 tab 的 list 筛选项
  const onFilterItem = (val) => {
    // 如果点击的是当前的筛选项，则直接收起筛选项，不要加载数据
    // 这里选择 tabList[0] 的原因，是目前只有它有 list
    if (
      state.currentSort === state.tabList[0].list[val].sort &&
      state.currentOrder === state.tabList[0].list[val].order
    ) {
      state.showFilter = false;
      return;
    }
    state.showFilter = false;

    // 设置筛选条件
    state.curFilter = val;
    state.tabList[0].name = state.tabList[0].list[val].label;
    state.currentSort = state.tabList[0].list[val].sort;
    state.currentOrder = state.tabList[0].list[val].order;
    // 清空 + 加载数据
    emptyList();
    getList();
  };

  async function getList() {
    if (state.isLoading) {
      return;
    }
    state.isLoading = true;
    state.loadError = false;
    state.loadStatus = 'loading';
    try {
      const params = {
        pageNo: state.pagination.pageNo,
        pageSize: state.pagination.pageSize,
        sortField: state.currentSort,
        sortAsc: state.currentOrder,
        categoryId: state.categoryId || undefined,
        keyword: state.keyword || undefined,
        flavor: state.flavor || undefined,
        origin: state.origin || undefined,
      };
      const { code, data } = await SpuApi.getSpuPage(params);
      if (code !== 0 || !data) {
        state.loadError = true;
        state.loadStatus = 'more';
        return;
      }
      const rawList = Array.isArray(data.list) ? data.list : [];
      // 分页防重复：按商品 id 去重
      const freshList = rawList.filter((item) => {
        if (!item || loadedIdSet.has(item.id)) {
          return false;
        }
        loadedIdSet.add(item.id);
        return true;
      });
      // 拼接结算信息（营销）
      if (freshList.length > 0) {
        await OrderApi.getSettlementProduct(freshList.map((item) => item.id).join(',')).then((res) => {
          if (res.code !== 0) {
            return;
          }
          appendSettlementProduct(freshList, res.data);
        });
      }
      state.pagination.list = concat(state.pagination.list, freshList);
      state.pagination.total = data.total || 0;
      state.loadStatus = state.pagination.list.length < state.pagination.total ? 'more' : 'noMore';
      mountMasonry();
    } catch (err) {
      // 加载失败时保留已加载商品并允许用户点击重试
      state.loadError = true;
      state.loadStatus = 'more';
    } finally {
      state.isLoading = false;
    }
  }

  // 加载更多
  function loadMore() {
    if (state.isLoading || state.loadStatus === 'noMore') {
      return;
    }
    if (!state.loadError) {
      state.pagination.pageNo++;
    }
    getList();
  }

  onLoad((options) => {
    state.categoryId = options.categoryId;
    state.keyword = options.keyword;
    getList(state.currentSort, state.currentOrder);
  });

  // 上拉加载更多
  onReachBottom(() => {
    loadMore();
  });
</script>

<style lang="scss" scoped>
  .goods-list-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #6e6e73;
    --v2-text-faint: #86868b;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.06);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    padding-bottom: 24rpx;
    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .goods-list-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .goods-list-box {
    width: 50%;
    box-sizing: border-box;

    .left-list {
      margin-right: 10rpx;
      margin-bottom: 20rpx;
    }

    .right-list {
      margin-left: 10rpx;
      margin-bottom: 20rpx;
    }
  }

  .goods-box {
    &:nth-last-of-type(1) {
      margin-bottom: 0 !important;
    }

    &:nth-child(2n) {
      margin-right: 0;
    }
  }

  .list-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 88rpx;
    min-height: 88rpx;
    color: #263b32;

    .sicon-goods-card {
      font-size: 38rpx;
    }

    .sicon-goods-list {
      font-size: 38rpx;
    }
  }

  .goods-card {
    margin-left: 20rpx;
  }

  .list-filter-tabs {
    background-color: #fff;
  }

  .v2-filter-bar {
    border-top: 1rpx solid rgba(0, 0, 0, 0.04);
    background-color: #ffffff;
  }

  .v2-filter-scroll {
    white-space: nowrap;
    width: 100%;
  }

  .v2-filter-chip {
    display: inline-flex;
    align-items: center;
    min-height: 64rpx;
    padding: 0 24rpx;
    margin-right: 12rpx;
    border-radius: 999rpx;
    background-color: #f5f5f7;
    color: #6e6e73;
    font-size: 24rpx;

    &--active {
      background-color: #263b32;
      color: #ffffff;
    }

    &--clear {
      border: 1rpx solid rgba(0, 0, 0, 0.08);
      background-color: #ffffff;
      color: #263b32;
    }
  }

  .v2-load-error {
    color: #6e6e73;
    font-size: 26rpx;
  }

  .v2-retry-btn {
    min-height: 64rpx;
    padding: 0 26rpx;
    border-radius: 999rpx;
    background-color: #263b32;
    color: #ffffff;
    font-size: 24rpx;
  }

  .goods-list-apple-page :deep(.u-tabs) {
    border-bottom: 0;
    background: #ffffff;
  }

  .goods-list-apple-page :deep(.md-goods-card),
  .goods-list-apple-page :deep(.lg-goods-card) {
    border: 0;
    border-radius: 28rpx !important;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .goods-list-apple-page :deep(.md-img-box),
  .goods-list-apple-page :deep(.lg-img-box) {
    background: #f5f5f7;
  }

  .goods-list-apple-page :deep(.md-goods-content) {
    padding: 26rpx 24rpx;
  }

  .goods-list-apple-page :deep(.md-goods-title),
  .goods-list-apple-page :deep(.lg-goods-title) {
    color: #1d1d1f !important;
    font-family: var(--v2-font-sans);
    font-weight: 600;
    letter-spacing: 0;
  }

  .goods-list-apple-page :deep(.md-goods-subtitle),
  .goods-list-apple-page :deep(.lg-goods-subtitle) {
    color: #6e6e73 !important;
    font-weight: 400;
    line-height: 1.45;
  }

  .goods-list-apple-page :deep(.md-goods-price),
  .goods-list-apple-page :deep(.sl-goods-price) {
    color: #1d1d1f !important;
    font-weight: 600;
    letter-spacing: -0.5rpx;
  }

  .goods-list-apple-page :deep(.goods-origin-price) {
    color: #86868b !important;
  }

  .goods-list-apple-page :deep(.sales-text) {
    color: #86868b;
    font-size: 22rpx;
    letter-spacing: 0;
  }

  .goods-list-apple-page :deep(.goods-md-box .cart-btn) {
    display: none;
  }

  .goods-list-apple-page :deep(.lg-goods-card .buy-box) {
    right: 20rpx;
    bottom: 20rpx;
    width: 140rpx;
    height: 88rpx;
    border-radius: 999rpx;
    background: #263b32;
    box-shadow: none;
    color: #ffffff;
    font-size: 22rpx;
  }

  .filter-list-box {
    padding: 28rpx 52rpx;

    .filter-item {
      font-size: 28rpx;
      font-weight: 500;
      color: var(--v2-text-primary, #2e2a27);
      line-height: normal;
      margin-bottom: 24rpx;

      &:nth-last-child(1) {
        margin-bottom: 0;
      }
    }

    .filter-item-active {
      color: var(--ui-BG-Main);
    }
  }

  .tab-item {
    height: 50px;
    position: relative;
    z-index: 11;

    .tab-title {
      font-size: 30rpx;
    }

    .cur-tab-title {
      font-weight: $font-weight-bold;
    }

    .tab-line {
      width: 60rpx;
      height: 6rpx;
      border-radius: 6rpx;
      position: absolute;
      left: 50%;
      transform: translateX(-50%);
      bottom: 10rpx;
      background-color: var(--ui-BG-Main);
      z-index: 12;
    }
  }
</style>
