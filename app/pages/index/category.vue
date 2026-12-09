<!-- 商品分类列表（V2 视觉与通用状态反馈 · FR-001~FR-003） -->
<template>
  <s-layout :bgStyle="{ color: '#f9f7f5' }" tabbar="/pages/index/category" title="分类">
    <view class="s-category v2-page">
      <!-- 分类加载中 -->
      <s-state-view
        v-if="state.categoryStatus === 'loading'"
        status="loading"
        title="正在加载商品分类..."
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
          <scroll-view scroll-y :style="[{ height: pageHeight + 'px' }]" @scrolltolower="handleScrollToLower">
            <image
              v-if="state.categoryList[state.activeMenu]?.picUrl"
              class="banner-img"
              :src="sheep.$url.cdn(state.categoryList[state.activeMenu].picUrl)"
              mode="widthFix"
            />

            <s-state-view
              v-if="(state.style === 'first_one' || state.style === 'first_two') && state.goodsStatus === 'error'"
              status="error"
              title="商品加载失败"
              action-text="重试"
              @retry="getGoodsList"
            />
            <s-state-view
              v-else-if="(state.style === 'first_one' || state.style === 'first_two') && state.goodsStatus === 'empty'"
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

  const state = reactive({
    style: 'second_one', // first_one（一级 - 样式一）, first_two（二级 - 样式二）, second_one（二级）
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
        width: 200rpx;
        box-sizing: border-box;
        height: 100%;
        padding-left: 12rpx;
        background-color: var(--v2-bg-subtle, #f1ede8);
        position: fixed;
        left: 0;

        .menu-item {
          width: 100%;
          height: 88rpx;
          position: relative;
          transition: all linear 0.2s;

          .menu-title {
            line-height: 32rpx;
            font-size: 28rpx;
            font-weight: 400;
            color: var(--v2-text-body, #4d4844);
            margin-left: 28rpx;
            position: relative;
            z-index: 0;

            &::before {
              content: '';
              width: 64rpx;
              height: 10rpx;
              background: linear-gradient(
                90deg,
                var(--v2-brand-olive, #70776b),
                var(--v2-bg-olive-tint, #eef0ec)
              ) !important;
              position: absolute;
              left: -64rpx;
              bottom: 0;
              z-index: -1;
              transition: all linear 0.2s;
            }
          }

          &.menu-item-active {
            background-color: var(--v2-bg-page, #f9f7f5);
            border-radius: 20rpx 0 0 20rpx;

            &::before {
              content: '';
              position: absolute;
              right: 0;
              bottom: -20rpx;
              width: 20rpx;
              height: 20rpx;
              background: radial-gradient(circle at 0 100%, transparent 20rpx, var(--v2-bg-page, #f9f7f5) 0);
            }

            &::after {
              content: '';
              position: absolute;
              top: -20rpx;
              right: 0;
              width: 20rpx;
              height: 20rpx;
              background: radial-gradient(circle at 0% 0%, transparent 20rpx, var(--v2-bg-page, #f9f7f5) 0);
            }

            .menu-title {
              font-weight: 600;
              color: var(--v2-text-primary, #332f2c);

              &::before {
                left: 0;
              }
            }
          }
        }
      }

      .goods-list-box {
        background-color: var(--v2-bg-page, #f9f7f5);
        width: calc(100vw - 200rpx);
        max-width: calc(100vw - 200rpx);
        box-sizing: border-box;
        padding: 10px;
        margin-left: 200rpx;
      }

      .banner-img {
        width: calc(100vw - 130px);
        border-radius: 12rpx;
        margin-bottom: 20rpx;
      }
    }
  }
</style>
