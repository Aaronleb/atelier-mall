<template>
  <view class="v2-page">
    <s-state-view status="empty" title="团长申请" description="审核通过后开放专属推广、现金佣金与提现能力（Lane F 实现中）" action-text="返回个人中心" @action="goUser" />
  </view>
</template>
<script setup>
const goUser = () => uni.switchTab({ url: '/pages/index/user' });
</script>
