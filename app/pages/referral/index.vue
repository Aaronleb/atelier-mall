<template>
  <view class="v2-page">
    <s-state-view status="empty" title="普通会员推荐" description="推荐好友完成有效首购即可获得积分奖励（Lane F 实现中）" action-text="返回首页" @action="goHome" />
  </view>
</template>
<script setup>
const goHome = () => uni.switchTab({ url: '/pages/index/index' });
</script>
