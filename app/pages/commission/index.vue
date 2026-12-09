<!-- 团长中心（V2 仅审核通过团长可见，非团长自动引导申请页） -->
<template>
  <s-layout
    navbar="inner"
    class="index-wrap"
    title="团长中心"
    :bgStyle="bgStyle"
    :onShareAppMessage="shareInfo"
  >
    <template v-if="state.approved">
      <!-- 团长信息 -->
      <commission-info />
      <!-- 佣金账户信息 -->
      <account-info />
      <!-- 功能菜单栏（已隐藏多级团队入口） -->
      <commission-menu />
      <!-- 佣金明细记录 -->
      <commission-log />
    </template>
    <s-state-view
      v-else-if="!state.checking"
      status="forbidden"
      title="暂未获得团长资格"
      description="仅审核通过的团长可访问专属推广、现金佣金与提现能力"
      action-text="前往团长申请"
      @action="goApply"
    />

    <!-- 权限弹窗 -->
    <commission-auth />
  </s-layout>
</template>

<script setup>
  import { computed, reactive } from 'vue';
  import { onShow } from '@dcloudio/uni-app';
  import commissionInfo from './components/commission-info.vue';
  import accountInfo from './components/account-info.vue';
  import commissionLog from './components/commission-log.vue';
  import commissionMenu from './components/commission-menu.vue';
  import commissionAuth from './components/commission-auth.vue';
  import BrokerageApi from '@/sheep/api/trade/brokerage';
  import sheep from '@/sheep';
  import { SharePageEnum } from '@/sheep/helper/const';

  const state = reactive({
    checking: true,
    approved: false,
  });

  const goApply = () => {
    uni.redirectTo({ url: '/pages/commission/apply' });
  };

  onShow(async () => {
    state.checking = true;
    try {
      const { code, data } = await BrokerageApi.getBrokerageUser();
      if (code === 0 && data?.brokerageEnabled) {
        state.approved = true;
      } else {
        state.approved = false;
        uni.redirectTo({ url: '/pages/commission/apply' });
      }
    } finally {
      state.checking = false;
    }
  });

  /** 分销邀请 */
  const shareInfo = computed(() => {
    return sheep.$platform.share.getShareInfo(
      {
        params: {
          page: SharePageEnum.HOME.value, // 用户通邀请进入到首页
        },
      },
      {
        type: 'user',
      },
    );
  });

  const bgStyle = {
    color: '#F7D598',
  };
</script>

<style lang="scss" scoped>
  :deep(.page-main) {
    background-size: 100% 100% !important;
  }
</style>
