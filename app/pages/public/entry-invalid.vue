<template>
  <view class="v2-page">
    <s-state-view
      status="empty"
      title="当前推广入口已失效"
      :description="reasonText"
      action-text="返回首页逛逛"
      full-height
      @action="goHome"
    />
  </view>
</template>
<script setup>
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
const reasonText = ref('该链接或二维码已停用、过期或目标商品暂不可售，请返回首页选购其他酒款');
onLoad((opts) => {
  if (opts && opts.reason) reasonText.value = decodeURIComponent(opts.reason);
});
const goHome = () => uni.switchTab({ url: '/pages/index/index' });
</script>
