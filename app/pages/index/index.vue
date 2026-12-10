<!-- 首页，支持店铺装修（V2 视觉与通用状态反馈 · FR-001~FR-003） -->
<template>
  <view class="v2-page home-apple-page">
    <s-layout
      title="杯间酒里"
      navbar="custom"
      tabbar="/pages/index/index"
      :bgStyle="layoutBgStyle"
      :navbarStyle="template?.navigationBar"
      onShareAppMessage
    >
      <!-- 加载中状态 -->
      <s-state-view
        v-if="pageStatus === 'loading'"
        status="loading"
        title="正在加载杯间酒里精选..."
        description="为您准备最新酒款与当季推荐"
        full-height
      />

      <!-- 加载失败状态 -->
      <s-state-view
        v-else-if="pageStatus === 'error'"
        status="error"
        title="首页加载失败"
        description="网络或配置服务暂时不可用，请重试或前往商品分类浏览"
        action-text="重新加载"
        full-height
        @retry="retryInit"
      />

      <!-- 空配置状态（保留核心导航可用） -->
      <s-state-view
        v-else-if="pageStatus === 'empty'"
        status="empty"
        title="首页内容整理中"
        description="您可以先前往商品分类或搜索浏览全部在售酒款"
        action-text="逛逛全部分类"
        full-height
        @action="goCategory"
      />

      <!-- 正常已发布装修模块 -->
      <template v-else>
        <s-block
          v-for="(item, index) in template.components"
          :key="index"
          :styles="item.property.style"
        >
          <s-block-item :type="item.id" :data="item.property" :styles="item.property.style" />
        </s-block>
      </template>
    </s-layout>

    <!-- 闪屏（PRD A20：运营可配置，每日首次展示） -->
    <view v-if="state.splash.show" class="splash-mask" @tap="closeSplash">
      <image class="splash-image" :src="state.splash.image" mode="aspectFill" />
      <view v-if="state.splash.story" class="splash-story">{{ state.splash.story }}</view>
      <view class="splash-skip" @tap.stop="closeSplash">跳过</view>
    </view>
  </view>
</template>

<script setup>
  import { computed, reactive } from 'vue';
  import { onLoad, onShow, onPageScroll, onPullDownRefresh } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import $share from '@/sheep/platform/share';
  import ShopConfigApi from '@/sheep/api/trade/shopConfig';
  import SStateView from '@/sheep/components/s-state-view/s-state-view.vue';
  import { rememberRefCode, bindPendingReferral } from '@/sheep/helper/referral';

  // 隐藏原生tabBar
  uni.hideTabBar({
    fail: () => {},
  });

  const template = computed(() => sheep.$store('app').template?.home);

  const layoutBgStyle = computed(() => {
    const pageStyle = template.value?.page || {};
    return {
      ...pageStyle,
      color: '#f5f5f7',
      backgroundColor: '#f5f5f7',
    };
  });

  const state = reactive({
    loading: false,
    loadError: false,
    splash: { show: false, image: '', story: '' },
  });

  const pageStatus = computed(() => {
    if (state.loading && !template.value) {
      return 'loading';
    }
    if (state.loadError && !template.value) {
      return 'error';
    }
    if (!template.value || !Array.isArray(template.value.components) || template.value.components.length === 0) {
      return 'empty';
    }
    return 'ready';
  });

  async function ensureTemplateLoaded(templateId) {
    state.loading = true;
    state.loadError = false;
    try {
      await sheep.$store('app').init(templateId);
    } catch (e) {
      state.loadError = true;
    } finally {
      state.loading = false;
    }
  }

  function retryInit() {
    ensureTemplateLoaded();
  }

  function goCategory() {
    sheep.$router.go('/pages/index/category');
  }

  // ========== 闪屏（PRD A20） ==========
  async function loadSplash() {
    try {
      const res = await ShopConfigApi.getConfig();
      if (res.code !== 0 || !res.data?.splashEnabled || !res.data?.splashImage) {
        return;
      }
      const today = new Date().toISOString().slice(0, 10);
      if (uni.getStorageSync('splashShownDate') === today) {
        return;
      }
      state.splash.image = res.data.splashImage;
      state.splash.story = res.data.splashStory || '';
      state.splash.show = true;
    } catch (e) {
      // 闪屏失败不阻断首页
    }
  }

  function closeSplash() {
    state.splash.show = false;
    uni.setStorageSync('splashShownDate', new Date().toISOString().slice(0, 10));
  }

  onLoad((options) => {
    loadSplash();
    // #ifdef MP
    // 小程序识别二维码（scene 支持 code=xxx&refCode=xxx）
    if (options.scene) {
      const scene = decodeURIComponent(options.scene);
      scene.split('&').forEach((pair) => {
        const index = pair.indexOf('=');
        if (index > 0) {
          options[pair.slice(0, index)] = pair.slice(index + 1);
        }
      });
    }
    // #endif

    // 推荐入口：登录前先缓存推荐码，登录成功后由 user store 自动补绑
    if (options.refCode) {
      rememberRefCode(options.refCode);
      if (sheep.$store('user').isLogin) {
        bindPendingReferral();
      }
    }

    // 预览模板或首次加载模板
    if (options.templateId) {
      ensureTemplateLoaded(options.templateId);
    } else if (!template.value) {
      ensureTemplateLoaded();
    }

    // 解析分享信息
    if (options.spm) {
      $share.decryptSpm(options.spm);
    }

    // 进入指定页面(完整页面路径)
    if (options.page) {
      sheep.$router.go(decodeURIComponent(options.page));
    }
  });

  onShow(async () => {
    // #ifdef APP-PLUS
    if (sheep.$platform.os === 'ios') {
      if (await sheep.$platform.checkNetwork()) {
        await ensureTemplateLoaded();
      }
    }
    // #endif
  });

  // 下拉刷新
  onPullDownRefresh(async () => {
    await ensureTemplateLoaded();
    uni.stopPullDownRefresh();
  });

  onPageScroll(() => {});
</script>

<style lang="scss" scoped>
  /* Apple-inspired homepage skin. Keep the published template and business logic intact. */
  .home-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #ffffff;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #6e6e73;
    --v2-text-faint: #86868b;
    --v2-text-on-dark: #ffffff;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.06);
    --v2-border-strong: rgba(0, 0, 0, 0.08);
    --v2-brand-brass: #263b32;
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);
    --v2-shadow-float: 0 12rpx 32rpx rgba(0, 0, 0, 0.06);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  /* Brand and search */
  .home-apple-page :deep(.brand-name) {
    font-size: 52rpx;
    font-weight: 600;
    line-height: 1.12;
    letter-spacing: -1rpx;
  }

  .home-apple-page :deep(.brand-latin) {
    padding-left: 0;
    border-left: 0;
    color: #86868b;
    font-weight: 500;
    letter-spacing: 2rpx;
  }

  .home-apple-page :deep(.brand-tagline) {
    margin-top: 12rpx;
    color: #6e6e73;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.member-entry) {
    border: 0;
    background: #ffffff;
    box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  }

  .home-apple-page :deep(.member-entry--hover) {
    background: #e8e8ed;
  }

  .home-apple-page :deep(.search-pill) {
    min-height: 88rpx;
    padding: 0 20rpx 0 28rpx;
    border: 1rpx solid rgba(0, 0, 0, 0.04);
    border-radius: 999rpx;
    background: #ffffff;
    box-shadow: none;
  }

  .home-apple-page :deep(.search-pill--hover) {
    background: #e8e8ed;
  }

  .home-apple-page :deep(.search-placeholder) {
    color: #86868b;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.search-action) {
    min-width: 88rpx;
    min-height: 88rpx;
    margin-left: 8rpx;
    border-radius: 999rpx;
    background: transparent;
    color: #263b32;
    font-size: 26rpx;
    letter-spacing: 0;
  }

  /* Hero */
  .home-apple-page :deep(.carousel-frame) {
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.06);
  }

  .home-apple-page :deep(.ui-swiper-dot.long .line-box.cur) {
    width: 24rpx;
    background: #263b32;
  }

  /* Navigation grid */
  .home-apple-page :deep(.grid-item-box) {
    min-height: 176rpx;
  }

  .home-apple-page :deep(.grid-item-box .img-box) {
    width: 96rpx;
    height: 96rpx;
    margin-bottom: 14rpx;
    border-radius: 32rpx;
    background: #ffffff;
    box-shadow: 0 6rpx 20rpx rgba(0, 0, 0, 0.04);
  }

  .home-apple-page :deep(.grid-item-box .menu-image) {
    width: 44rpx;
    height: 44rpx;
  }

  .home-apple-page :deep(.grid-item-box .grid-text) {
    color: #1d1d1f !important;
    font-size: 26rpx;
    font-weight: 500;
    letter-spacing: 0;
  }

  /* Section headings */
  .home-apple-page :deep(.section-title) {
    padding-top: 52rpx;
    padding-bottom: 24rpx;
  }

  .home-apple-page :deep(.section-title__title) {
    font-size: 36rpx;
    font-weight: 600;
    letter-spacing: -0.5rpx;
  }

  .home-apple-page :deep(.section-title__rule) {
    display: none;
  }

  .home-apple-page :deep(.section-title__sub) {
    margin-left: 16rpx;
    color: #86868b;
    font-size: 20rpx;
    letter-spacing: 1.5rpx;
  }

  .home-apple-page :deep(.section-title__more) {
    min-height: 88rpx;
    padding-left: 20rpx;
    color: #263b32;
    font-size: 24rpx;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.section-title__more--hover) {
    color: #1d1d1f;
  }

  /* Product cards */
  .home-apple-page :deep(.md-goods-card),
  .home-apple-page :deep(.sl-goods-card) {
    border: 0;
    border-radius: 28rpx !important;
    background: #ffffff;
    box-shadow: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);
  }

  .home-apple-page :deep(.md-img-box),
  .home-apple-page :deep(.sl-img-box) {
    background: #f5f5f7;
  }

  .home-apple-page :deep(.md-goods-content) {
    padding: 26rpx 24rpx 22rpx;
  }

  .home-apple-page :deep(.sl-goods-content) {
    padding: 30rpx 32rpx 28rpx;
  }

  .home-apple-page :deep(.md-goods-title),
  .home-apple-page :deep(.sl-goods-title) {
    color: #1d1d1f !important;
    font-weight: 600;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.md-goods-title) {
    font-size: 29rpx;
    line-height: 1.35;
  }

  .home-apple-page :deep(.sl-goods-title) {
    font-size: 36rpx;
    line-height: 1.3;
  }

  .home-apple-page :deep(.md-goods-subtitle),
  .home-apple-page :deep(.sl-goods-subtitle) {
    color: #6e6e73 !important;
    font-weight: 400;
    line-height: 1.45;
  }

  .home-apple-page :deep(.md-goods-price),
  .home-apple-page :deep(.sl-goods-price) {
    color: #1d1d1f !important;
    font-weight: 600;
    letter-spacing: -0.5rpx;
  }

  .home-apple-page :deep(.goods-origin-price) {
    color: #86868b !important;
  }

  .home-apple-page :deep(.md-goods-content > .ss-m-t-16.ss-flex.ss-flex-wrap),
  .home-apple-page :deep(.sl-goods-content > .ss-m-t-16.ss-flex.ss-flex-wrap) {
    align-items: center;
    min-height: 88rpx;
    margin-top: 8rpx !important;
    padding-right: 136rpx;
    box-sizing: border-box;
  }

  .home-apple-page :deep(.sl-goods-content > .ss-m-t-16.ss-flex.ss-flex-wrap) {
    padding-right: 152rpx;
  }

  .home-apple-page :deep(.sales-text) {
    margin-top: 0;
    color: #86868b;
    font-size: 22rpx;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.goods-md-box .cart-btn),
  .home-apple-page :deep(.goods-sl-box .cart-btn) {
    right: 20rpx;
    bottom: 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 128rpx;
    min-width: 128rpx;
    height: 88rpx;
    padding: 0;
    overflow: visible;
    border: 0 !important;
    border-radius: 999rpx;
    background: transparent !important;
    box-shadow: none;
    color: #ffffff !important;
    font-size: 24rpx;
    font-weight: 500;
    line-height: 1;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.goods-md-box .cart-btn::before),
  .home-apple-page :deep(.goods-sl-box .cart-btn::before) {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    z-index: 0;
    width: 112rpx;
    height: 64rpx;
    border-radius: 999rpx;
    background: #263b32;
    transform: translate(-50%, -50%);
    transition: background-color 0.2s ease, transform 0.2s ease;
  }

  .home-apple-page :deep(.cart-btn__label) {
    position: relative;
    z-index: 1;
  }

  .home-apple-page :deep(.goods-sl-box .cart-btn) {
    width: 144rpx;
    min-width: 144rpx;
  }

  .home-apple-page :deep(.goods-sl-box .cart-btn::before) {
    width: 128rpx;
  }

  .home-apple-page :deep(.cart-btn.button-hover) {
    background: transparent !important;
  }

  .home-apple-page :deep(.cart-btn.button-hover::before) {
    background: #1c2e27;
    transform: translate(-50%, -50%) scale(0.96);
  }

  /* Bottom navigation; safe-area sizing remains owned by su-tabbar. */
  .home-apple-page :deep(.u-tabbar__content) {
    background: rgba(255, 255, 255, 0.94) !important;
    box-shadow: 0 -1rpx 0 rgba(0, 0, 0, 0.06);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .home-apple-page :deep(.u-tabbar__content__item-wrapper) {
    height: 56px;
  }

  .home-apple-page :deep(.u-tabbar-item) {
    min-height: 56px;
  }

  .home-apple-page :deep(.u-tabbar-item::before) {
    display: none;
  }

  .home-apple-page :deep(.u-page__item__slot-icon) {
    width: 21px;
    height: 21px;
  }

  .home-apple-page :deep(.u-tabbar-item__text) {
    color: #86868b !important;
    font-size: 11px;
    font-weight: 500;
    letter-spacing: 0;
  }

  .home-apple-page :deep(.u-tabbar-item--active .u-tabbar-item__text) {
    color: #263b32 !important;
    font-weight: 600;
  }

  .home-apple-page :deep(.u-tabbar-item:not(.u-tabbar-item--active) .u-page__item__slot-icon) {
    filter: grayscale(1);
    opacity: 0.65;
  }

  @media (max-width: 340px) {
    .home-apple-page :deep(.brand-name) {
      font-size: 46rpx;
    }

    .home-apple-page :deep(.section-title) {
      padding-top: 44rpx;
    }

    .home-apple-page :deep(.section-title__title) {
      font-size: 34rpx;
    }

    .home-apple-page :deep(.section-title__sub) {
      margin-left: 12rpx;
      font-size: 18rpx;
      letter-spacing: 1rpx;
    }

    .home-apple-page :deep(.section-title__more) {
      padding-left: 12rpx;
      font-size: 22rpx;
    }

    .home-apple-page :deep(.md-goods-content) {
      padding: 22rpx 18rpx 18rpx;
    }

    .home-apple-page :deep(.md-goods-title) {
      font-size: 27rpx;
    }

    .home-apple-page :deep(.md-goods-subtitle) {
      font-size: 21rpx;
    }

    .home-apple-page :deep(.md-goods-price) {
      font-size: 34rpx;
    }

    .home-apple-page :deep(.goods-md-box .cart-btn) {
      right: 16rpx;
      bottom: 16rpx;
      width: 104rpx;
      min-width: 104rpx;
      font-size: 22rpx;
    }

    .home-apple-page :deep(.goods-md-box .cart-btn::before) {
      width: 88rpx;
    }

    .home-apple-page :deep(.md-goods-content > .ss-m-t-16.ss-flex.ss-flex-wrap) {
      padding-right: 112rpx;
    }
  }

  .splash-mask {
    position: fixed;
    inset: 0;
    z-index: 9999;
    background: var(--v2-brand-olive-dark, #545a50);
  }

  .splash-image {
    width: 100%;
    height: 100%;
  }

  .splash-story {
    position: absolute;
    left: 48rpx;
    right: 48rpx;
    bottom: 140rpx;
    color: var(--v2-text-inverse, #f9f7f5);
    font-size: 30rpx;
    line-height: 1.6;
    letter-spacing: 2rpx;
  }

  .splash-skip {
    position: absolute;
    top: 88rpx;
    right: 32rpx;
    padding: 10rpx 26rpx;
    border-radius: 30rpx;
    background: rgba(51, 47, 44, 0.45);
    color: var(--v2-text-inverse, #f9f7f5);
    font-size: 24rpx;
  }
</style>
