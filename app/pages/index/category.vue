<!-- 商品分类列表（V2 视觉与通用状态反馈 · FR-001~FR-003） -->
<template>
  <s-layout :bgStyle="{ color: '#f7f3ec' }" tabbar="/pages/index/category" title="分类">
    <view class="s-category v2-page">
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
          padding: 22rpx 24rpx 18rpx;
          font-size: 20rpx;
          line-height: 1.4;
          color: var(--v2-text-muted);
          letter-spacing: 2rpx;
        }
        position: fixed;
        left: 0;

        .menu-item {
          width: 100%;
          min-height: 104rpx;
          position: relative;
          transition: background-color 0.2s ease, color 0.2s ease;

          .menu-title {
            line-height: 1.4;
            font-size: 26rpx;
            font-weight: 400;
            letter-spacing: 1rpx;
            color: var(--v2-text-secondary);
            margin-left: 24rpx;
            margin-right: 12rpx;
            position: relative;
            z-index: 1;
          }

          &.menu-item-active {
            background-color: var(--v2-bg-page);

            &::before {
              content: '';
              position: absolute;
              left: 0;
              top: 34rpx;
              width: 6rpx;
              height: 36rpx;
              border-radius: 0 4rpx 4rpx 0;
              background-color: var(--v2-brand-brass);
            }

            .menu-title {
              font-weight: 600;
              color: var(--v2-brand-forest);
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
        padding: 28rpx 26rpx 26rpx;
        margin-bottom: 28rpx;
        background: var(--v2-brand-forest);
        border-radius: 6rpx 24rpx 24rpx 24rpx;
        box-shadow: var(--v2-shadow-float);
      }

      .category-hero-kicker {
        margin-bottom: 14rpx;
        font-size: 20rpx;
        line-height: 1.3;
        letter-spacing: 2rpx;
        color: var(--v2-brand-brass);
      }

      .category-hero-title {
        font-family: var(--v2-font-serif);
        font-size: 34rpx;
        line-height: 1.3;
        font-weight: var(--v2-fw-medium);
        letter-spacing: 2rpx;
        color: var(--v2-text-on-dark);
      }

      .category-hero-desc {
        margin-top: 10rpx;
        font-size: 22rpx;
        line-height: 1.5;
        letter-spacing: 1rpx;
        color: var(--v2-text-on-dark-muted);
      }

      .category-hero-action {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 80rpx;
        margin-top: 22rpx;
        padding: 0 20rpx;
        border: 1rpx solid rgba(247, 243, 236, 0.35);
        border-radius: 10rpx;
        color: var(--v2-text-on-dark);
        font-size: 22rpx;
        letter-spacing: 1rpx;
      }
    }
  }
</style>
