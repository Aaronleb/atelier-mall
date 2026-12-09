<template>
  <el-dialog v-model="visible" title="支付对账异常列表" width="960px" destroy-on-close>
    <el-form :inline="true" :model="queryParams" class="mb-12px">
      <el-form-item label="订单号">
        <el-input
          v-model="queryParams.orderNo"
          clearable
          placeholder="请输入交易订单号"
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="处理状态">
        <el-select
          v-model="queryParams.handleStatus"
          clearable
          placeholder="全部"
          class="!w-150px"
        >
          <el-option :value="0" label="待处理" />
          <el-option :value="1" label="已核查处理" />
          <el-option :value="2" label="已忽略" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="订单号" prop="orderNo" min-width="160" />
      <el-table-column label="支付单号" prop="payOrderId" width="110" />
      <el-table-column label="异常类型" prop="exceptionType" width="150">
        <template #default="{ row }">
          <el-tag type="danger">
            {{ row.exceptionType === 'AMOUNT_MISMATCH' ? '支付金额不一致' : row.exceptionType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="订单实付 / 实收(元)" width="170">
        <template #default="{ row }">
          <span>{{ fenToYuan(row.orderPayPrice || 0) }} / </span>
          <span class="text-red-500 font-bold">{{ fenToYuan(row.actualPayPrice || 0) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="处理状态" prop="handleStatus" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.handleStatus === 0" type="warning">待处理</el-tag>
          <el-tag v-else-if="row.handleStatus === 1" type="success">已核查处理</el-tag>
          <el-tag v-else type="info">已忽略</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="详情说明" prop="detailMessage" min-width="180" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.handleStatus === 0"
            v-hasPermi="['trade:pay-reconcile:handle']"
            link
            type="primary"
            @click="handleResolve(row, 1)"
          >
            标记已处理
          </el-button>
          <el-button
            v-if="row.handleStatus === 0"
            v-hasPermi="['trade:pay-reconcile:handle']"
            link
            type="info"
            @click="handleResolve(row, 2)"
          >
            忽略
          </el-button>
          <span v-else class="text-12px text-gray-400">{{ row.handleRemark || '已处理' }}</span>
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </el-dialog>
</template>

<script lang="ts" setup>
import request from '@/config/axios'
import { fenToYuan } from '@/utils'

defineOptions({ name: 'PayReconcileExceptionDialog' })

interface IPayReconcileExceptionItem {
  id: number
  orderId: number
  orderNo: string
  payOrderId: number
  exceptionType: string
  orderPayPrice: number
  actualPayPrice: number
  handleStatus: number
  handleRemark?: string
  detailMessage?: string
}

const message = useMessage()
const visible = ref(false)
const loading = ref(false)
const total = ref(0)
const list = ref<IPayReconcileExceptionItem[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  orderNo: undefined as string | undefined,
  handleStatus: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const res = await request.get({
      url: '/trade/pay-reconcile/page',
      params: queryParams
    })
    list.value = res?.list || []
    total.value = res?.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const handleResolve = async (row: IPayReconcileExceptionItem, handleStatus: number) => {
  try {
    const { value: handleRemark } = await message.prompt(
      handleStatus === 1 ? '请输入核查处理备注' : '请输入忽略原因',
      '支付对账异常处理'
    )
    await request.put({
      url: '/trade/pay-reconcile/handle',
      data: { id: row.id, handleStatus, handleRemark }
    })
    message.success('处理成功')
    await getList()
  } catch {}
}

const open = () => {
  visible.value = true
  handleQuery()
}

defineExpose({ open })
</script>
