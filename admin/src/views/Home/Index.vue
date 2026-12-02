<script lang="ts" setup>
  /**
   * 后台首页：品牌直营商城经营看板
   * 直接复用 MALL 商城系统的首页看板（销售额/订单/会员/趋势/快捷入口）
   */
  import MallHome from '@/views/mall/home/index.vue';

  defineOptions({ name: 'HomeIndex' });
</script>

<template>
  <MallHome />
</template>
