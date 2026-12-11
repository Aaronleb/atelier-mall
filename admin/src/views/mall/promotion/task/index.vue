<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="任务名称">
        <el-input
          v-model="queryParams.name"
          class="!w-200px"
          clearable
          placeholder="请输入任务名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.type" class="!w-160px" clearable placeholder="全部">
          <el-option
            v-for="item in typeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button type="primary" @click="openForm()"
          ><Icon icon="ep:plus" class="mr-5px" />新增任务</el-button
        >
        <el-button @click="openRecord"><Icon icon="ep:tickets" class="mr-5px" />领取记录</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="80" />
      <el-table-column label="任务名称" prop="name" min-width="140" />
      <el-table-column label="类型" width="110">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column label="任务说明" prop="description" min-width="220" show-overflow-tooltip />
      <el-table-column label="条件值" prop="conditionValue" width="90" />
      <el-table-column label="奖励" min-width="160">
        <template #default="{ row }">
          <span v-if="row.rewardCouponTemplateIds"
            >券×{{ couponCount(row.rewardCouponTemplateIds) }}</span
          >
          <span v-if="row.rewardPoint"> + {{ row.rewardPoint }} 积分</span>
        </template>
      </el-table-column>
      <el-table-column label="权重" prop="weight" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">{{
            row.status === 0 ? '启用' : '停用'
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openForm(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <el-dialog v-model="formVisible" :title="form.id ? '编辑任务' : '新增任务'" width="560px">
    <el-form label-width="100px">
      <el-form-item label="任务名称"
        ><el-input v-model="form.name" placeholder="如：新人注册礼"
      /></el-form-item>
      <el-form-item label="任务类型">
        <el-select v-model="form.type" class="!w-full">
          <el-option
            v-for="item in typeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="任务说明"
        ><el-input v-model="form.description" type="textarea" :rows="2"
      /></el-form-item>
      <el-form-item label="条件值">
        <el-input-number v-model="form.conditionValue" :min="0" class="!w-160px" />
        <span class="ml-8px text-12px text-gray-500">注册天数 / 资料项数 / 订单数</span>
      </el-form-item>
      <el-form-item label="奖励券模板">
        <el-input
          v-model="form.rewardCouponTemplateIds"
          placeholder="优惠券模板编号，逗号分隔，可留空"
        />
      </el-form-item>
      <el-form-item label="奖励积分">
        <el-input-number v-model="form.rewardPoint" :min="0" class="!w-160px" />
      </el-form-item>
      <el-form-item label="权重"
        ><el-input-number v-model="form.weight" :min="0" class="!w-160px"
      /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="recordVisible" title="任务领取记录" width="760px">
    <el-table :data="records" v-loading="recordLoading">
      <el-table-column label="用户编号" prop="userId" width="100" />
      <el-table-column label="任务类型" width="110">
        <template #default="{ row }">{{ typeText(row.taskType) }}</template>
      </el-table-column>
      <el-table-column label="奖励积分" prop="rewardPoint" width="100" />
      <el-table-column
        label="奖励券编号"
        prop="rewardCouponIds"
        min-width="160"
        show-overflow-tooltip
      />
      <el-table-column label="领取时间" prop="claimTime" width="180" />
    </el-table>
    <Pagination
      :total="recordTotal"
      v-model:page="recordParams.pageNo"
      v-model:limit="recordParams.pageSize"
      @pagination="getRecords"
    />
  </el-dialog>
</template>

<script setup lang="ts">
import * as TaskApi from '@/api/mall/promotion/task'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'TradeTask' })

const typeOptions = [
  { value: 1, label: '新人注册' },
  { value: 2, label: '资料完善' },
  { value: 3, label: '首单' },
  { value: 4, label: '复购' }
]
const typeText = (type: number) => typeOptions.find((item) => item.value === type)?.label || '-'
const couponCount = (ids: string) => (ids ? ids.split(',').filter(Boolean).length : 0)

const loading = ref(false)
const list = ref<TaskApi.TaskConfigVO[]>([])
const total = ref(0)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  type: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await TaskApi.getTaskPage(queryParams)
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

const submitting = ref(false)
const formVisible = ref(false)
const form = reactive<any>({})
const openForm = (row?: TaskApi.TaskConfigVO) => {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(
    form,
    row
      ? { ...row }
      : {
          type: 1,
          weight: 0,
          status: 0,
          rewardPoint: 0,
          conditionValue: 0,
          rewardCouponTemplateIds: ''
        }
  )
  formVisible.value = true
}
const submitForm = async () => {
  if (!form.name) {
    ElMessage.warning('请填写任务名称')
    return
  }
  submitting.value = true
  try {
    if (form.id) {
      await TaskApi.updateTask(form)
    } else {
      await TaskApi.createTask(form)
    }
    ElMessage.success('保存成功')
    formVisible.value = false
    await getList()
  } finally {
    submitting.value = false
  }
}
const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除该任务配置？', '提示', { type: 'warning' })
  await TaskApi.deleteTask(id)
  ElMessage.success('删除成功')
  await getList()
}

const recordVisible = ref(false)
const recordLoading = ref(false)
const records = ref<any[]>([])
const recordTotal = ref(0)
const recordParams = reactive({ pageNo: 1, pageSize: 10 })
const getRecords = async () => {
  recordLoading.value = true
  try {
    const data = await TaskApi.getTaskRecordPage(recordParams)
    records.value = data.list || []
    recordTotal.value = data.total || 0
  } finally {
    recordLoading.value = false
  }
}
const openRecord = () => {
  recordVisible.value = true
  getRecords()
}

onMounted(() => {
  getList()
})
</script>
