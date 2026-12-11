<template>
  <ContentWrap title="店铺配置">
    <el-form :model="form" label-width="120px" v-loading="loading">
      <el-form-item label="开启闪屏">
        <el-switch v-model="form.splashEnabled" />
        <span class="ml-8px text-12px text-gray-500">开启后用户首次进入商城展示闪屏</span>
      </el-form-item>
      <el-form-item label="闪屏图片">
        <el-input v-model="form.splashImage" placeholder="图片地址，如 /static/demo/banner1.png" />
      </el-form-item>
      <el-form-item label="闪屏故事内容">
        <el-input
          v-model="form.splashStory"
          type="textarea"
          :rows="2"
          placeholder="闪屏上可跳转的品牌故事摘要"
        />
      </el-form-item>
      <el-form-item label="品牌故事">
        <el-input
          v-model="form.brandStory"
          type="textarea"
          :rows="4"
          placeholder="品牌故事富文本/纯文本"
        />
      </el-form-item>
      <el-form-item label="搜索热词">
        <el-input
          v-model="form.searchHotWords"
          placeholder="多个热词用英文逗号分隔，如：威士忌,干红,礼盒"
        />
      </el-form-item>
      <el-form-item label="客服二维码">
        <el-input v-model="form.kefuQrcode" placeholder="企微客服二维码图片地址" />
      </el-form-item>
      <el-form-item label="企微客服号">
        <el-input v-model="form.kefuWecom" placeholder="企业微信客服号" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="onSave">保存配置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>
</template>

<script setup lang="ts">
import * as ConfigApi from '@/api/mall/trade/shopConfig'
import { ElMessage } from 'element-plus'

defineOptions({ name: 'TradeShopConfig' })

const loading = ref(false)
const submitting = ref(false)
const form = reactive<ConfigApi.ShopConfigVO>({})

const getConfig = async () => {
  loading.value = true
  try {
    const data = await ConfigApi.getShopConfig()
    Object.assign(form, data || {})
  } finally {
    loading.value = false
  }
}

const onSave = async () => {
  submitting.value = true
  try {
    await ConfigApi.saveShopConfig(form)
    ElMessage.success('保存成功')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  getConfig()
})
</script>
