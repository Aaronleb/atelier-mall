<!-- 商品分类列表（V2 视觉与通用状态反馈 · FR-001~FR-003） -->
<template>
  <view class="v2-page category-apple-page">
    <s-layout
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
      tabbar="/pages/index/category"
      title="分类"
    >
      <view class="s-category">
      <!-- 分类加载中 -->
      <s-state-view
        v-if="state.categoryStatus === 'loading'"
        status="loading"
        title="正在加载商品分类…"
        full-height
      />

      <!-- 分类加载失败 -->
      <s-state-view
        v-else-if="state.categoryStatus === 'error'"
        status="error"
        title="分类加载失败"
        description="无法获取商品分类目录，请检查网络后重试"
        action-text="重新加载"
        full-height
        @retry="reloadCategories"
      />

      <!-- 分类为空 -->
      <s-state-view
        v-else-if="state.categoryStatus === 'empty'"
        status="empty"
        title="暂无商品分类"
        description="商品分类正在上架整理中，可先返回首页看看推荐酒款"
        action-text="返回首页"
        full-height
        @action="goHome"
      />

      <!-- 正常分类视图 -->
      <view v-else class="three-level-wrap ss-flex ss-col-top">
        <!-- 商品分类（左） -->
        <view class="side-menu-wrap" :style="[{ top: Number(statusBarHeight + 88) + 'rpx' }]">
          <scroll-view scroll-y :style="[{ height: pageHeight + 'px' }]">
            <view class="side-menu-caption">按风味挑选</view>
            <view
              class="menu-item ss-flex"
              v-for="(item, index) in state.categoryList"
              :key="item.id"
              :class="[{ 'menu-item-active': index === state.activeMenu }]"
              @tap="onMenu(index)"
            >
              <view class="menu-title ss-line-1">
                {{ item.name }}
              </view>
            </view>
          </scroll-view>
        </view>
        <!-- 商品分类（右） -->
        <view class="goods-list-box" v-if="state.categoryList?.length">
          <scroll-view
            scroll-y
            :style="[{ height: pageHeight + 'px' }]"
            @scrolltolower="handleScrollToLower"
          >
            <view class="category-hero">
              <text class="category-hero-kicker">杯间选酒指南</text>
              <text class="category-hero-title v2-heading">
                {{ state.categoryList[state.activeMenu]?.name }}
              </text>
              <text class="category-hero-desc">从风味与场景，找到适合的一杯</text>
              <view
                class="category-hero-action"
                role="button"
                @tap="
                  sheep.$router.go('/pages/goods/list', {
                    categoryId: state.categoryList[state.activeMenu]?.id,
                  })
                "
              >
                查看本类全部酒款
              </view>
            </view>

            <s-state-view
              v-if="
                (state.style === 'first_one' || state.style === 'first_two') &&
                state.goodsStatus === 'error'
              "
              status="error"
              title="商品加载失败"
              action-text="重试"
              @retry="getGoodsList"
            />
            <s-state-view
              v-else-if="
                (state.style === 'first_one' || state.style === 'first_two') &&
                state.goodsStatus === 'empty'
              "
              status="empty"
              title="该分类暂无在售商品"
              description="换个分类看看，或前往搜索查找心仪酒款"
              action-text="去搜索"
              @action="goSearch"
            />
            <template v-else>
              <first-one v-if="state.style === 'first_one'" :pagination="state.pagination" />
              <first-two v-if="state.style === 'first_two'" :pagination="state.pagination" />
              <second-one
                v-if="state.style === 'second_one'"
                :data="state.categoryList"
                :activeMenu="state.activeMenu"
              />
            </template>

            <uni-load-more
              v-if="
                (state.style === 'first_one' || state.style === 'first_two') &&
                state.pagination.total > 0
              "
              :status="state.loadStatus"
              :content-text="{
                contentdown: '点击查看更多',
              }"
              @tap="loadMore"
            />
          </scroll-view>
        </view>
      </view>
      </view>
    </s-layout>
  </view>
</template>

<script setup>
  import secondOne from './components/second-one.vue';
  import firstOne from './components/first-one.vue';
  import firstTwo from './components/first-two.vue';
  import SStateView from '@/sheep/components/s-state-view/s-state-view.vue';
  import sheep from '@/sheep';
  import CategoryApi from '@/sheep/api/product/category';
  import SpuApi from '@/sheep/api/product/spu';
  import { onShow } from '@dcloudio/uni-app';
  import { computed, reactive } from 'vue';
  import { concat } from '@/sheep/helper/lodash';
  import { handleTree } from '@/sheep/helper/utils';

  uni.hideTabBar({
    fail: () => {},
  });

  const state = reactive({
    // 目前 product_category 只有一级分类（parentId 全为 0），second_one 二级样式无内容可渲染，
    // 因此默认使用一级样式 first_one 直接展示当前分类下的商品。
    style: 'first_one', // first_one（一级 - 样式一）, first_two（二级 - 样式二）, second_one（二级）
    categoryList: [], // 商品分类树
    activeMenu: 0, // 选中的一级菜单，在 categoryList 的下标
    categoryStatus: 'loading', // loading | ready | empty | error
    goodsStatus: 'ready', // ready | empty | error

    pagination: {
      // 商品分页
      list: [], // 商品列表
      total: 0, // 商品总数
      pageNo: 1,
      pageSize: 6,
    },
    loadStatus: '',
  });

  const { safeArea } = sheep.$platform.device;
  const pageHeight = computed(() => safeArea.height - 44 - 50);
  const statusBarHeight = sheep.$platform.device.statusBarHeight * 2;

  // 加载商品分类
  async function getList() {
    state.categoryStatus = state.categoryList.length ? 'ready' : 'loading';
    try {
      const { code, data } = await CategoryApi.getCategoryList();
      if (code !== 0) {
        state.categoryStatus = 'error';
        return;
      }
      state.categoryList = handleTree(data || []);
      state.categoryStatus = state.categoryList.length > 0 ? 'ready' : 'empty';
    } catch (e) {
      state.categoryStatus = 'error';
    }
  }

  async function reloadCategories() {
    await getList();
    if (state.categoryStatus === 'ready') {
      initMenuIndex();
    }
  }

  // 选中菜单
  const onMenu = (val) => {
    if (!state.categoryList.length) {
      return;
    }
    state.activeMenu = val;
    if (state.style === 'first_one' || state.style === 'first_two') {
      state.pagination.pageNo = 1;
      state.pagination.list = [];
      state.pagination.total = 0;
      getGoodsList();
    }
  };

  // 加载商品列表
  async function getGoodsList() {
    if (!state.categoryList[state.activeMenu]) {
      return;
    }
    state.loadStatus = 'loading';
    state.goodsStatus = 'ready';
    try {
      const res = await SpuApi.getSpuPage({
        categoryId: state.categoryList[state.activeMenu].id,
        pageNo: state.pagination.pageNo,
        pageSize: state.pagination.pageSize,
      });
      if (res.code !== 0) {
        state.goodsStatus = 'error';
        state.loadStatus = 'more';
        return;
      }
      state.pagination.list = concat(state.pagination.list, res.data?.list || []);
      state.pagination.total = res.data?.total || 0;
      state.goodsStatus = state.pagination.list.length > 0 ? 'ready' : 'empty';
      state.loadStatus = state.pagination.list.length < state.pagination.total ? 'more' : 'noMore';
    } catch (e) {
      state.goodsStatus = 'error';
      state.loadStatus = 'more';
    }
  }

  // 加载更多商品
  function loadMore() {
    if (state.loadStatus === 'noMore') {
      return;
    }
    state.pagination.pageNo++;
    getGoodsList();
  }

  function initMenuIndex() {
    if (!state.categoryList.length) {
      return;
    }
    const appStore = sheep.$store('app');
    const tabbarParams = appStore.paramsForTabbar || {};
    const id = tabbarParams.id;
    appStore.clearParamsForTabbar();
    const foundCategory = state.categoryList.find((category) => category.id === Number(id));
    onMenu(foundCategory ? state.categoryList.indexOf(foundCategory) : 0);
  }

  function goHome() {
    sheep.$router.go('/pages/index/index');
  }

  function goSearch() {
    sheep.$router.go('/pages/index/search');
  }

  onShow(async () => {
    await getList();
    if (state.categoryStatus === 'ready') {
      initMenuIndex();
    }
  });

  function handleScrollToLower() {
    if (state.style === 'first_one' || state.style === 'first_two') {
      loadMore();
    }
  }
</script>

<style lang="scss" scoped>
  .category-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #6e6e73;
    --v2-text-faint: #86868b;
    --v2-text-on-dark: #ffffff;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.06);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .category-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .s-category {
    background-color: var(--v2-bg-page, #f9f7f5);
    width: 100%;
    overflow-x: hidden;
    box-sizing: border-box;

    :deep() {
      .side-menu-wrap {
        width: 180rpx;
        box-sizing: border-box;
        height: 100%;
        padding-top: 8rpx;
        background-color: var(--v2-bg-subtle);

        .side-menu-caption {
          padding: 24rpx 12rpx 20rpx;
          font-size: 18rpx;
          line-height: 1.4;
          color: var(--v2-text-muted);
          letter-spacing: 1rpx;
          text-align: center;
        }
        position: fixed;
        left: 0;

        .menu-item {
          width: calc(100% - 16rpx);
          min-height: 96rpx;
          margin: 0 8rpx 8rpx;
          position: relative;
          border-radius: 20rpx;
          transition: background-color 0.2s ease, color 0.2s ease;

          .menu-title {
            width: 100%;
            margin: 0 8rpx;
            position: relative;
            z-index: 1;
            color: var(--v2-text-secondary);
            font-size: 24rpx;
            font-weight: 400;
            line-height: 1.4;
            letter-spacing: 0;
            text-align: center;
          }

          &.menu-item-active {
            background-color: #ffffff;
            box-shadow: 0 6rpx 20rpx rgba(0, 0, 0, 0.04);

            &::before {
              display: none;
            }

            .menu-title {
              color: var(--v2-brand-forest);
              font-weight: 600;
            }
          }
        }
      }

      .goods-list-box {
        background-color: var(--v2-bg-page);
        width: calc(100vw - 180rpx);
        max-width: calc(100vw - 180rpx);
        box-sizing: border-box;
        padding: 20rpx 20rpx 0;
        margin-left: 180rpx;
      }

      .category-hero {
        display: flex;
        flex-direction: column;
        align-items: flex-start;
        padding: 30rpx 28rpx;
        margin-bottom: 24rpx;
        border-radius: 24rpx;
        background: #ffffff;
        box-shadow: var(--v2-shadow-card);
      }

      .category-hero-kicker {
        margin-bottom: 12rpx;
        color: #86868b;
        font-size: 20rpx;
        line-height: 1.3;
        letter-spacing: 1.5rpx;
      }

      .category-hero-title {
        color: #1d1d1f;
        font-family: var(--v2-font-sans);
        font-size: 34rpx;
        font-weight: 600;
        line-height: 1.3;
        letter-spacing: 0;
      }

      .category-hero-desc {
        margin-top: 10rpx;
        color: #6e6e73;
        font-size: 22rpx;
        line-height: 1.5;
        letter-spacing: 0;
      }

      .category-hero-action {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 88rpx;
        margin-top: 22rpx;
        padding: 0 24rpx;
        border: 0;
        border-radius: 999rpx;
        background: #f5f5f7;
        color: #263b32;
        font-size: 22rpx;
        letter-spacing: 0;
      }
      /* Compact product cards for the narrow category pane */
      .goods-box {
        margin-bottom: 20rpx;
      }

      .sl-goods-card {
        border: 0;
        border-radius: 24rpx !important;
        background: #ffffff;
        box-shadow: var(--v2-shadow-card);
      }

      .sl-img-box {
        height: 480rpx;
        background: #f5f5f7;
      }

      .sl-goods-content {
        padding: 24rpx;
      }

      .sl-goods-title {
        color: #1d1d1f !important;
        font-family: var(--v2-font-sans);
        font-size: 28rpx;
        font-weight: 600;
        letter-spacing: 0;
      }

      .sl-goods-subtitle {
        color: #6e6e73 !important;
        font-size: 22rpx;
        line-height: 1.45;
      }

      .sl-goods-price {
        color: #1d1d1f !important;
        font-size: 34rpx;
        font-weight: 600;
      }

      .goods-origin-price {
        color: #86868b !important;
      }

      .sl-goods-content > .ss-m-t-16.ss-flex.ss-flex-wrap {
        align-items: center;
        min-height: 88rpx;
        margin-top: 8rpx !important;
        padding-right: 140rpx;
        box-sizing: border-box;
      }

      .sales-text {
        margin-top: 0;
        color: #86868b;
        font-size: 20rpx;
        letter-spacing: 0;
      }

      .sl-goods-card .buy-box {
        right: 20rpx;
        bottom: 20rpx;
        width: 132rpx;
        height: 88rpx;
        border-radius: 999rpx;
        background: #263b32;
        box-shadow: none;
        color: #ffffff;
        font-size: 22rpx;
      }
    }
  }

  .category-apple-page :deep(.u-tabbar__content) {
    background: rgba(255, 255, 255, 0.94) !important;
    box-shadow: 0 -1rpx 0 rgba(0, 0, 0, 0.06);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .category-apple-page :deep(.u-tabbar-item::before) {
    display: none;
  }

  .category-apple-page :deep(.u-tabbar-item__text) {
    color: #86868b !important;
    font-weight: 500;
    letter-spacing: 0;
  }

  .category-apple-page :deep(.u-tabbar-item--active .u-tabbar-item__text) {
    color: #263b32 !important;
    font-weight: 600;
  }

  .category-apple-page :deep(.u-tabbar-item:not(.u-tabbar-item--active) .u-page__item__slot-icon) {
    filter: grayscale(1);
    opacity: 0.65;
  }
</style>
