<template>
  <span v-if="false"></span>
</template>
<script setup lang="tsx">
defineOptions({ name: 'DocAlert' })

// 保留入参，页面上的 <doc-alert> 不用逐个删除；交付版不展示第三方文档入口
defineProps({
  title: { type: String },
  url: { type: String }
})
</script>
