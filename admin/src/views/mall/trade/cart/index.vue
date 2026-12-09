<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" class="-mb-15px" label-width="80px">
      <el-form-item label="会员编号">
        <el-input-number
          v-model="queryParams.userId"
          placeholder="会员编号"
          :min="1"
          controls-position="right"
          class="!w-180px"
        />
      </el-form-item>
      <el-form-item label="SPU 编号">
        <el-input-number
          v-model="queryParams.spuId"
          placeholder="商品 SPU"
          :min="1"
          controls-position="right"
          class="!w-180px"
        />
      </el-form-item>
      <el-form-item label="加入时间">
        <el-date-picker
          v-model="queryParams.createTime"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="!w-340px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" />查询
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" />重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="购物车编号" prop="id" width="110" align="center" />
      <el-table-column label="会员" min-width="150">
        <template #default="{ row }">
          <div>ID: {{ row.userId }}</div>
          <div class="text-xs text-gray-500">{{ row.userNickname || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <div>SPU #{{ row.spuId }} {{ row.spuName || '' }}</div>
          <div class="text-xs text-gray-500">SKU #{{ row.skuId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="规格" min-width="180">
        <template #default="{ row }">
          {{ (row.skuProperties || []).length ? row.skuProperties.join(' / ') : '默认规格' }}
        </template>
      </el-table-column>
      <el-table-column label="数量" prop="count" width="90" align="center" />
      <el-table-column label="选中" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.selected ? 'success' : 'info'">{{ row.selected ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="加入时间" prop="createTime" width="170" :formatter="dateFormatter" />
    </el-table>
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>
</template>

<script setup lang="ts">
  import { dateFormatter } from '@/utils/formatTime'
  import * as CartApi from '@/api/mall/trade/cart'

  defineOptions({ name: 'TradeCartQuery' })

  const loading = ref(false)
  const list = ref<CartApi.CartVO[]>([])
  const total = ref(0)
  const queryParams = reactive({
    pageNo: 1,
    pageSize: 10,
    userId: undefined as number | undefined,
    spuId: undefined as number | undefined,
    createTime: undefined as string[] | undefined,
  })

  const getList = async () => {
    loading.value = true
    try {
      const data = await CartApi.getCartPage(queryParams)
      list.value = data.list || []
      total.value = data.total || 0
    } finally {
      loading.value = false
    }
  }

  const handleQuery = () => {
    queryParams.pageNo = 1
    getList()
  }

  const resetQuery = () => {
    queryParams.userId = undefined
    queryParams.spuId = undefined
    queryParams.createTime = undefined
    handleQuery()
  }

  onMounted(getList)
</script>
