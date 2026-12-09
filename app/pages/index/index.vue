<!-- 首页，支持店铺装修（V2 视觉与通用状态反馈 · FR-001~FR-003） -->
<template>
  <view class="v2-page">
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
      color: '#f9f7f5',
      ...pageStyle,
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
