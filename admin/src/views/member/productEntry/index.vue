<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="入口名称">
        <el-input
          v-model="queryParams.name"
          class="!w-180px"
          clearable
          placeholder="入口名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="渠道码">
        <el-input
          v-model="queryParams.channelCode"
          class="!w-180px"
          clearable
          placeholder="唯一渠道码"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" class="!w-120px" clearable placeholder="全部">
          <el-option label="启用" :value="0" />
          <el-option label="停用" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button type="primary" @click="openForm()"
          ><Icon icon="ep:plus" class="mr-5px" />新增商品入口</el-button
        >
        <el-button type="success" plain @click="openStats()">效果统计与导出</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="80" />
      <el-table-column label="入口名称" prop="name" min-width="150" />
      <el-table-column label="唯一渠道码" prop="channelCode" width="150" />
      <el-table-column label="目标商品" min-width="190">
        <template #default="{ row }">
          <div>SPU #{{ row.spuId }} {{ row.spuName || '' }}</div>
          <el-tag v-if="row.spuOffShelfRisk" type="danger" size="small" class="mt-4px">
            风险：{{ row.spuStatusText || '已下架' }}
          </el-tag>
          <el-tag v-else type="success" size="small" class="mt-4px">
            {{ row.spuStatusText || '在架可售' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="落地路径" min-width="220">
        <template #default="{ row }">
          <span class="text-12px text-gray-500">{{ fullEntryUrl(row.entryPath) }}</span>
          <el-button link type="primary" class="ml-6px" @click="copyPath(row.entryPath)"
            >复制</el-button
          >
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">{{
            row.status === 0 ? '启用' : '停用'
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openForm(row)">编辑</el-button>
          <el-button type="warning" link @click="toggleStatus(row)">
            {{ row.status === 0 ? '停用' : '启用' }}
          </el-button>
          <el-button type="success" link @click="openStats(row)">效果</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 新增/编辑弹窗 -->
  <el-dialog
    v-model="formVisible"
    :title="form.id ? '编辑商品专属入口' : '新增商品专属入口'"
    width="560px"
  >
    <el-form label-width="100px">
      <el-form-item label="入口名称"
        ><el-input v-model="form.name" placeholder="如：线下品鉴会专属商品码"
      /></el-form-item>
      <el-form-item label="唯一渠道码"
        ><el-input v-model="form.channelCode" placeholder="留空自动生成，需全局唯一"
      /></el-form-item>
      <el-form-item label="目标 SPU ID">
        <el-input-number v-model="form.spuId" :min="1" class="!w-220px" />
        <div v-if="form.id" class="text-12px text-gray-500 mt-4px">
          修改目标商品后将自动写入变更历史，历史访问与订单事实仍按原 SPU 保留
        </div>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注/原因"
        ><el-input v-model="form.remark" type="textarea" :rows="2"
      /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>

  <!-- 效果统计弹窗（FR-092） -->
  <el-dialog v-model="statsVisible" title="商品专属入口效果统计" width="900px">
    <el-alert
      v-if="statsData.metricDefinition"
      :title="statsData.metricDefinition"
      type="info"
      :closable="false"
      class="mb-12px"
    />
    <div class="flex items-center justify-between mb-12px text-13px text-gray-500">
      <span
        >最近更新时间：{{ statsData.lastUpdatedTime || '-' }}（时区：{{
          statsData.timezone || 'Asia/Shanghai'
        }}）</span
      >
      <el-button type="primary" size="small" @click="handleExport">导出 Excel</el-button>
    </div>
    <el-table :data="statsData.list || []" border size="small">
      <el-table-column label="入口名称" prop="entryName" min-width="140" />
      <el-table-column label="渠道码" prop="channelCode" width="130" />
      <el-table-column label="当前 SPU" prop="currentSpuId" width="95" />
      <el-table-column label="访问次数" prop="visitCount" width="90" />
      <el-table-column label="访问人数" prop="visitorCount" width="90" />
      <el-table-column label="注册会员数" prop="registerCount" width="100" />
      <el-table-column label="支付订单数" prop="paidOrderCount" width="100" />
      <el-table-column label="销售额(元)" width="110">
        <template #default="{ row }">{{ ((row.paidAmount || 0) / 100).toFixed(2) }}</template>
      </el-table-column>
    </el-table>

    <div v-if="(statsData.spuBreakdown || []).length" class="mt-16px">
      <div class="font-600 mb-8px text-13px">按历史目标 SPU 事实核对明细</div>
      <el-table :data="statsData.spuBreakdown" border size="small">
        <el-table-column label="渠道码" prop="channelCode" width="130" />
        <el-table-column label="当时目标 SPU" prop="spuId" width="120" />
        <el-table-column label="访问次数" prop="visitCount" width="90" />
        <el-table-column label="访问人数" prop="visitorCount" width="90" />
        <el-table-column label="注册数" prop="registerCount" width="90" />
        <el-table-column label="支付订单" prop="paidOrderCount" width="90" />
        <el-table-column label="销售额(元)">
          <template #default="{ row }">{{ ((row.paidAmount || 0) / 100).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import * as ProductEntryApi from '@/api/member/productEntry'
import download from '@/utils/download'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'MemberProductEntry' })

const loading = ref(false)
const list = ref<ProductEntryApi.ProductEntryVO[]>([])
const total = ref(0)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  channelCode: '',
  status: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await ProductEntryApi.getProductEntryPage(queryParams)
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

const H5_BASE = String(import.meta.env.VITE_MALL_H5_DOMAIN || '').replace(/\/$/, '')

const fullEntryUrl = (path?: string) => {
  if (!path) return ''
  if (/^https?:\/\//i.test(path)) return path
  return `${H5_BASE}${path.startsWith('/') ? path : `/${path}`}`
}

const copyPath = (path?: string) => {
  if (!path) return
  navigator.clipboard?.writeText(fullEntryUrl(path))
  ElMessage.success('入口链接已复制')
}

const submitting = ref(false)
const formVisible = ref(false)
const form = reactive<any>({})
const openForm = (row?: ProductEntryApi.ProductEntryVO) => {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(
    form,
    row ? { ...row } : { name: '', channelCode: '', spuId: undefined, status: 0, remark: '' }
  )
  formVisible.value = true
}

const submitForm = async () => {
  if (!form.name || !form.spuId) {
    ElMessage.warning('请填写入口名称与目标商品 SPU ID')
    return
  }
  submitting.value = true
  try {
    if (form.id) {
      await ProductEntryApi.updateProductEntry(form)
    } else {
      await ProductEntryApi.createProductEntry(form)
    }
    ElMessage.success('保存成功')
    formVisible.value = false
    await getList()
  } finally {
    submitting.value = false
  }
}

const toggleStatus = async (row: ProductEntryApi.ProductEntryVO) => {
  const next = row.status === 0 ? 1 : 0
  await ElMessageBox.confirm(`确认${next === 1 ? '停用' : '启用'}入口「${row.name}」？`, '提示', {
    type: 'warning'
  })
  await ProductEntryApi.updateProductEntryStatus(row.id!, next)
  ElMessage.success('状态已更新')
  await getList()
}

const handleDelete = async (id?: number) => {
  if (!id) return
  await ElMessageBox.confirm('确认删除该商品专属入口？', '提示', { type: 'warning' })
  await ProductEntryApi.deleteProductEntry(id)
  ElMessage.success('删除成功')
  await getList()
}

const statsVisible = ref(false)
const statsFilter = reactive<any>({})
const statsData = reactive<any>({ list: [], spuBreakdown: [] })

const openStats = async (row?: ProductEntryApi.ProductEntryVO) => {
  statsFilter.entryId = row?.id
  statsFilter.channelCode = row?.channelCode
  const data = await ProductEntryApi.getProductEntryStats(statsFilter)
  Object.assign(statsData, data || {})
  statsVisible.value = true
}

const handleExport = async () => {
  const data = await ProductEntryApi.exportProductEntryStats(statsFilter)
  download.excel(data, '商品专属入口效果统计.xls')
}

onMounted(() => {
  getList()
})
</script>
