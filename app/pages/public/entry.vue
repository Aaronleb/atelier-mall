<!-- 商品专属链接/二维码落地页（V2 FR-091）：解析入口后直达目标商品，失效时给出明确提示 -->
<template>
  <view class="v2-page entry-page">
    <s-state-view
      :status="state.status"
      :title="state.title"
      :description="state.description"
      :action-text="state.status === 'error' ? '返回首页逛逛' : ''"
      full-height
      @action="goHome"
    />
  </view>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import ProductEntryApi from '@/sheep/api/member/productEntry';
  import { getOrCreateVisitorId } from '@/sheep/helper/visitor';
  import SStateView from '@/sheep/components/s-state-view/s-state-view.vue';

  const state = reactive({
    status: 'loading',
    title: '正在打开专属商品...',
    description: '正在校验推广入口，请稍候',
    started: false,
  });

  function extractCode(options = {}) {
    if (options.code) {
      return options.code;
    }
    if (options.scene) {
      const scene = decodeURIComponent(options.scene);
      const matched = scene.match(/(?:^|&)code=([^&]+)/);
      return matched ? matched[1] : scene;
    }
    if (options.q) {
      const url = decodeURIComponent(options.q);
      const matched = url.match(/[?&]code=([^&]+)/);
      return matched ? matched[1] : '';
    }
    return '';
  }

  function showError(message) {
    state.status = 'error';
    state.title = '推广入口已失效';
    state.description = message || '该链接或二维码已停用、过期或目标商品暂不可售，请返回首页选购其他酒款';
  }

  function goHome() {
    uni.switchTab({ url: '/pages/index/index' });
  }

  onLoad(async (options) => {
    if (state.started) {
      return;
    }
    state.started = true;
    const code = extractCode(options || {});
    if (!code) {
      showError('推广入口参数缺失或已失效');
      return;
    }
    try {
      const res = await ProductEntryApi.resolve(code, getOrCreateVisitorId());
      const data = (res && res.data) || {};
      if (!res || res.code !== 0 || !data.valid || !data.targetPath) {
        showError((data && data.message) || (res && res.msg));
        return;
      }
      uni.redirectTo({
        url: data.targetPath,
        fail: () => {
          showError('目标商品暂时无法打开，请返回首页重试');
        },
      });
    } catch (e) {
      showError('网络异常，暂时无法打开推广入口');
    }
  });
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  .entry-page {
    min-height: 100vh;
    background: var(--v2-bg-page, #f9f7f5);
  }
</style>
