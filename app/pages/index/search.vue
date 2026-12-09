<!-- 搜索界面（V2 视觉与通用状态反馈 · FR-001~FR-003） -->
<template>
  <s-layout :bgStyle="{ color: '#f9f7f5' }" class="set-wrap" title="搜索">
    <view class="v2-page ss-p-x-24 ss-p-b-40">
      <view class="search-bar-row ss-flex ss-col-center">
        <uni-search-bar
          v-model="state.keyword"
          class="ss-flex-1"
          radius="33"
          placeholder="搜索酒款名称、产地或风味"
          cancelButton="none"
          :focus="true"
          @confirm="onSearch(state.keyword)"
          @clear="onClearSearch"
        />
        <button class="search-submit-btn ss-reset-button" @tap="onSearch(state.keyword)">
          搜索
        </button>
      </view>

      <!-- 未提交搜索：展示搜索历史与热门搜索 -->
      <template v-if="!state.hasSearched">
        <view v-if="state.historyList.length" class="ss-m-t-20">
          <view class="ss-flex ss-row-between ss-col-center">
            <view class="search-section-title">搜索历史</view>
            <button class="clean-history ss-reset-button" @tap="onDeleteHistory">清空历史</button>
          </view>
          <view class="ss-flex ss-col-center ss-row-left ss-flex-wrap ss-m-t-16">
            <button
              class="history-btn ss-reset-button"
              @tap="onSearch(item)"
              v-for="(item, index) in state.historyList"
              :key="index"
            >
              {{ item }}
            </button>
          </view>
        </view>

        <!-- 热门搜索（PRD A20：运营可配置） -->
        <view v-if="state.hotWords.length" class="ss-m-t-30">
          <view class="search-section-title">热门搜索</view>
          <view class="ss-flex ss-col-center ss-row-left ss-flex-wrap ss-m-t-16">
            <button
              class="history-btn ss-reset-button"
              v-for="(item, index) in state.hotWords"
              :key="'hot-' + index"
              @tap="onSearch(item)"
            >
              {{ item }}
            </button>
          </view>
        </view>
      </template>

      <!-- 已提交搜索：统一状态反馈（loading / error / empty / results） -->
      <template v-else>
        <s-state-view
          v-if="state.searchStatus === 'loading'"
          status="loading"
          title="正在搜索精选酒款..."
        />

        <s-state-view
          v-else-if="state.searchStatus === 'error'"
          status="error"
          title="搜索请求失败"
          description="请检查网络后重试，或清空关键词重新输入"
          action-text="重新搜索"
          @retry="onSearch(state.keyword)"
        />

        <view v-else-if="state.searchStatus === 'empty'">
          <s-state-view
            status="empty"
            :title="`未找到与“${state.keyword}”相关的商品`"
            description="建议换个关键词，或清空搜索条件浏览全部分类商品"
            action-text="清空关键词"
            @action="onClearSearch"
          />
          <view class="empty-extra-actions ss-flex ss-row-center">
            <button class="v2-btn-primary" @tap="goHome">返回首页</button>
            <button class="v2-btn-secondary ss-m-l-20" @tap="goAllGoods">浏览全部商品</button>
          </view>
        </view>

        <!-- 两列商品卡展示（FR-001 验收标准 + FR-002 国内电商标准按钮语义） -->
        <view v-else class="result-section">
          <view class="ss-flex ss-row-between ss-col-center ss-m-b-20">
            <text class="result-count">共找到 {{ state.total }} 款相关商品</text>
            <text class="result-more" @tap="goGoodsListWithKeyword">查看完整列表 ›</text>
          </view>
          <view class="goods-grid">
            <view
              class="goods-card"
              v-for="item in state.resultList"
              :key="item.id"
              @tap="goGoodsDetail(item.id)"
            >
              <image
                class="goods-pic"
                :src="sheep.$url.cdn(item.picUrl)"
                mode="aspectFill"
              />
              <view class="goods-info">
                <text class="goods-name ss-line-2">{{ item.name }}</text>
                <view class="goods-price-row">
                  <text class="goods-price">¥{{ formatPrice(item.price) }}</text>
                </view>
                <view class="goods-actions">
                  <button
                    class="goods-btn-cart ss-reset-button"
                    @tap.stop="goGoodsDetail(item.id)"
                  >
                    加入购物车
                  </button>
                  <button
                    class="goods-btn-buy ss-reset-button"
                    @tap.stop="goGoodsDetail(item.id)"
                  >
                    立即购买
                  </button>
                </view>
              </view>
            </view>
          </view>
        </view>
      </template>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import sheep from '@/sheep';
  import { onLoad } from '@dcloudio/uni-app';
  import ShopConfigApi from '@/sheep/api/trade/shopConfig';
  import SpuApi from '@/sheep/api/product/spu';
  import SStateView from '@/sheep/components/s-state-view/s-state-view.vue';

  const state = reactive({
    keyword: '',
    historyList: [],
    hotWords: [],
    hasSearched: false,
    searchStatus: 'ready', // loading | ready | empty | error
    resultList: [],
    total: 0,
  });

  function formatPrice(cent) {
    return (Number(cent || 0) / 100).toFixed(2);
  }

  // 提交搜索
  async function onSearch(rawKeyword) {
    const keyword = String(rawKeyword || '').trim();
    if (!keyword) {
      uni.showToast({ title: '请输入搜索关键词', icon: 'none' });
      return;
    }
    state.keyword = keyword;
    state.hasSearched = true;
    state.searchStatus = 'loading';
    saveSearchHistory(keyword);

    try {
      const res = await SpuApi.getSpuPage({
        keyword,
        pageNo: 1,
        pageSize: 20,
      });
      if (res.code !== 0) {
        state.searchStatus = 'error';
        return;
      }
      state.resultList = res.data?.list || [];
      state.total = res.data?.total || 0;
      state.searchStatus = state.resultList.length > 0 ? 'ready' : 'empty';
    } catch (e) {
      state.searchStatus = 'error';
    }
  }

  function onClearSearch() {
    state.keyword = '';
    state.hasSearched = false;
    state.resultList = [];
    state.total = 0;
    state.searchStatus = 'ready';
  }

  function goGoodsListWithKeyword() {
    sheep.$router.go('/pages/goods/list', { keyword: state.keyword });
  }

  function goGoodsDetail(id) {
    sheep.$router.go('/pages/goods/index', { id });
  }

  function goHome() {
    sheep.$router.go('/pages/index/index');
  }

  function goAllGoods() {
    sheep.$router.go('/pages/goods/list');
  }

  // 把「UTF-8 被当成 Latin-1/CP1252 再存回去」的历史词还原成中文
  const CP1252_EXTRA = {
    0x20ac: 0x80, 0x201a: 0x82, 0x0192: 0x83, 0x201e: 0x84, 0x2026: 0x85,
    0x2020: 0x86, 0x2021: 0x87, 0x02c6: 0x88, 0x2030: 0x89, 0x0160: 0x8a,
    0x2039: 0x8b, 0x0152: 0x8c, 0x017d: 0x8e, 0x2018: 0x91, 0x2019: 0x92,
    0x201c: 0x93, 0x201d: 0x94, 0x2022: 0x95, 0x2013: 0x96, 0x2014: 0x97,
    0x02dc: 0x98, 0x2122: 0x99, 0x0161: 0x9a, 0x203a: 0x9b, 0x0153: 0x9c,
    0x017e: 0x9e, 0x0178: 0x9f,
  };

  function repairMojibake(raw) {
    const text = String(raw ?? '');
    if (!text) return text;
    const bytes = [];
    for (const ch of text) {
      const code = ch.codePointAt(0);
      if (code < 256) bytes.push(code);
      else if (CP1252_EXTRA[code] != null) bytes.push(CP1252_EXTRA[code]);
      else return text;
    }
    try {
      const fixed = new TextDecoder('utf-8', { fatal: true }).decode(new Uint8Array(bytes));
      const cjkCount = (value) => (value.match(/[\u4e00-\u9fff]/g) || []).length;
      if (cjkCount(fixed) > cjkCount(text)) return fixed;
    } catch (e) {
      // 不是这类乱码，保持原文
    }
    return text;
  }

  function normalizeHistory(list) {
    const next = [];
    (Array.isArray(list) ? list : []).forEach((item) => {
      const word = repairMojibake(item).trim();
      if (word && !next.includes(word)) next.push(word);
    });
    return next.slice(0, 10);
  }

  // 保存搜索历史
  function saveSearchHistory(keyword) {
    if (state.historyList.includes(keyword)) {
      state.historyList.splice(state.historyList.indexOf(keyword), 1);
    }
    state.historyList.unshift(keyword);
    if (state.historyList.length > 10) {
      state.historyList.length = 10;
    }
    uni.setStorageSync('searchHistory', state.historyList);
  }

  function onDeleteHistory() {
    uni.showModal({
      title: '提示',
      content: '确认清空搜索历史吗？',
      success: function (res) {
        if (res.confirm) {
          state.historyList = [];
          uni.removeStorageSync('searchHistory');
        }
      },
    });
  }

  onLoad(async (options) => {
    state.historyList = normalizeHistory(uni.getStorageSync('searchHistory') || []);
    uni.setStorageSync('searchHistory', state.historyList);
    try {
      const res = await ShopConfigApi.getConfig();
      if (res.code === 0 && res.data?.searchHotWords) {
        state.hotWords = res.data.searchHotWords
          .split(',')
          .map((w) => repairMojibake(w).trim())
          .filter(Boolean);
      }
    } catch (e) {
      // 热门搜索加载失败不阻断搜索主流程
    }
    if (options?.keyword) {
      onSearch(options.keyword);
    }
  });
</script>

<style lang="scss" scoped>
  .search-bar-row {
    padding-top: 12rpx;
  }

  .uni-searchbar {
    padding-left: 0;
  }

  .search-submit-btn {
    margin-left: 16rpx;
    padding: 0 28rpx;
    height: 68rpx;
    line-height: 68rpx;
    border-radius: var(--v2-radius-pill, 999rpx);
    background-color: var(--v2-brand-olive, #70776b);
    color: var(--v2-text-inverse, #f9f7f5);
    font-size: 26rpx;
  }

  .search-section-title {
    font-weight: 600;
    color: var(--v2-text-primary, #332f2c);
    font-size: 28rpx;
    font-family: var(--v2-font-serif);
  }

  .clean-history {
    font-weight: 400;
    color: var(--v2-text-muted, #8a827b);
    font-size: 24rpx;
  }

  .history-btn {
    padding: 0 32rpx;
    height: 60rpx;
    line-height: 60rpx;
    background: var(--v2-bg-subtle, #f1ede8);
    border-radius: 30rpx;
    font-size: 26rpx;
    color: var(--v2-text-body, #4d4844);
    max-width: 690rpx;
    margin: 0 18rpx 18rpx 0;
  }

  .empty-extra-actions {
    margin-top: -24rpx;
  }

  .result-section {
    margin-top: 24rpx;
  }

  .result-count {
    font-size: 24rpx;
    color: var(--v2-text-secondary, #6e6761);
  }

  .result-more {
    font-size: 24rpx;
    color: var(--v2-brand-olive-dark, #545a50);
  }

  .goods-grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
  }

  .goods-card {
    width: 48.5%;
    margin-bottom: 20rpx;
    background-color: var(--v2-bg-card, #ffffff);
    border: 1rpx solid var(--v2-border-subtle, #e7e1d8);
    border-radius: var(--v2-radius-md, 16rpx);
    overflow: hidden;
    display: flex;
    flex-direction: column;
  }

  .goods-pic {
    width: 100%;
    height: 320rpx;
    background-color: var(--v2-bg-subtle, #f1ede8);
  }

  .goods-info {
    padding: 18rpx 16rpx 20rpx;
    display: flex;
    flex-direction: column;
    flex: 1;
  }

  .goods-name {
    font-size: 26rpx;
    line-height: 1.45;
    color: var(--v2-text-primary, #332f2c);
    min-height: 74rpx;
  }

  .goods-price-row {
    margin-top: 12rpx;
  }

  .goods-price {
    font-size: 30rpx;
    font-weight: 600;
    color: var(--v2-brand-olive-dark, #545a50);
  }

  .goods-actions {
    margin-top: 16rpx;
    display: flex;
    gap: 10rpx;
  }

  .goods-btn-cart {
    flex: 1;
    height: 56rpx;
    line-height: 56rpx;
    font-size: 22rpx;
    border-radius: var(--v2-radius-pill, 999rpx);
    border: 1rpx solid var(--v2-brand-olive, #70776b);
    color: var(--v2-brand-olive-dark, #545a50);
    background-color: transparent;
  }

  .goods-btn-buy {
    flex: 1;
    height: 56rpx;
    line-height: 56rpx;
    font-size: 22rpx;
    border-radius: var(--v2-radius-pill, 999rpx);
    background-color: var(--v2-brand-olive, #70776b);
    color: var(--v2-text-inverse, #f9f7f5);
  }
</style>
