<!-- 首页，支持店铺装修 -->
<template>
  <view v-if="template">
    <s-layout
      title="首页"
      navbar="custom"
      tabbar="/pages/index/index"
      :bgStyle="template.page"
      :navbarStyle="template.navigationBar"
      onShareAppMessage
    >
      <s-block
        v-for="(item, index) in template.components"
        :key="index"
        :styles="item.property.style"
      >
        <s-block-item :type="item.id" :data="item.property" :styles="item.property.style" />
      </s-block>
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
  // 隐藏原生tabBar
  uni.hideTabBar({
    fail: () => {},
  });

  const template = computed(() => sheep.$store('app').template?.home);

  // ========== 闪屏（PRD A20） ==========
  const state = reactive({
    splash: { show: false, image: '', story: '' },
  });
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
  // 在此处拦截改变一下首页轮播图 此处先写死后期复活 放到启动函数里
  // (async function() {
  // console.log('原代码首页定制化数据',template)
  // let {
  // 	data
  // } = await index2Api.decorate();
  // console.log('首页导航配置化过高无法兼容',JSON.parse(data[1].value))
  // 改变首页底部数据 但是没有通过数组id获取商品数据接口
  // let {
  // 	data: datas
  // } = await index2Api.spids();
  // template.value.data[9].data.goodsIds = datas.list.map(item => item.id);
  // template.value.data[0].data.list = JSON.parse(data[0].value).map(item => {
  // 	return {
  // 		src: item.picUrl,
  // 		url: item.url,
  // 		title: item.name,
  // 		type: "image"
  // 	}
  // })
  // }())

  onLoad((options) => {
    loadSplash();
    // #ifdef MP
    // 小程序识别二维码
    if (options.scene) {
      const sceneParams = decodeURIComponent(options.scene).split('=');
      console.log('sceneParams=>', sceneParams);
      options[sceneParams[0]] = sceneParams[1];
    }
    // #endif

    // 预览模板
    if (options.templateId) {
      sheep.$store('app').init(options.templateId);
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

  onShow(async() => {
    // #ifdef APP-PLUS
    // ios首次授权网络，需要重新加载一次应用初始化
    // 可能需要考虑上uni.onNetworkStatusChange，uni.offNetworkStatusChange组合拳以及主动主动唤起权限申请
    // 一开始放app.vue，感觉负载太重，搬到这里来了。
    // 如果你的首页不是这个页面，需要把代码搬过去。
    if (sheep.$platform.os === 'ios') {
      if (await sheep.$platform.checkNetwork()) {
        await sheep.$store('app').init();
      }
    }
    // #endif
  });

  // 下拉刷新
  onPullDownRefresh(() => {
    sheep.$store('app').init();
    setTimeout(function () {
      uni.stopPullDownRefresh();
    }, 800);
  });

  onPageScroll(() => {});
</script>

<style>
  .splash-mask {
    position: fixed;
    inset: 0;
    z-index: 9999;
    background: #16312b;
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
    color: #f7f4ee;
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
    background: rgba(0, 0, 0, 0.35);
    color: #fff;
    font-size: 24rpx;
  }
</style>