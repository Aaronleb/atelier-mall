<template>
  <ContentWrap>
    <el-form :model="queryParams" :inline="true" label-width="80px" class="-mb-15px">
      <el-form-item label="统计周期" prop="periodType">
        <el-select
          v-model="queryParams.periodType"
          placeholder="全部周期"
          clearable
          class="!w-180px"
        >
          <el-option label="按月 (MONTHLY)" value="MONTHLY" />
          <el-option label="按季 (QUARTERLY)" value="QUARTERLY" />
          <el-option label="按年 (YEARLY)" value="YEARLY" />
          <el-option label="自定义 (CUSTOM)" value="CUSTOM" />
        </el-select>
      </el-form-item>
      <el-form-item label="周期标识" prop="periodKey">
        <el-input
          v-model="queryParams.periodKey"
          placeholder="如 2026-12"
          clearable
          class="!w-180px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">搜索</el-button>
        <el-button type="primary" @click="openForm()">新增预算</el-button>
        <el-button
          type="warning"
          plain
          v-hasPermi="['member:point:manual-adjust']"
          @click="manualAdjustRef?.open()"
        >
          人工调整积分
        </el-button>
        <el-button type="success" plain @click="reconcileRef?.open()"> 对账核查 </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="预算名称" prop="budgetName" min-width="180" />
      <el-table-column label="周期" width="150" align="center">
        <template #default="{ row }"> {{ row.periodType }} / {{ row.periodKey }} </template>
      </el-table-column>
      <el-table-column label="使用进度" min-width="200">
        <template #default="{ row }">
          <el-progress
            :percentage="calcPercent(row.usedBudget, row.totalBudget)"
            :status="calcStatus(row)"
          />
          <div class="text-12px text-gray-500 mt-4px">
            已用 {{ row.usedBudget || 0 }} / 总额 {{ row.totalBudget }}（预警阈值
            {{ row.warnThresholdPercent }}%）
          </div>
        </template>
      </el-table-column>
      <el-table-column label="超预算策略" prop="exceedPolicy" width="160" align="center">
        <template #default="{ row }">
          <el-tag :type="row.exceedPolicy === 'BLOCK' ? 'danger' : 'warning'">
            {{ row.exceedPolicy === 'BLOCK' ? '硬阻断 (BLOCK)' : '预警留痕' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="预警/超限" width="130" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.exceedCount > 0" type="danger">超限 {{ row.exceedCount }} 次</el-tag>
          <el-tag v-else-if="row.warnTriggered" type="warning">已触发预警</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">
            {{ row.status === 0 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openForm(row)">编辑</el-button>
          <el-button link type="warning" @click="toggleStatus(row)">
            {{ row.status === 0 ? '停用' : '启用' }}
          </el-button>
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

  <!-- 新增/编辑预算弹窗 -->
  <Dialog
    v-model="formVisible"
    :title="formData.id ? '编辑积分预算' : '新增积分预算'"
    width="560px"
  >
    <el-form :model="formData" label-width="110px">
      <el-form-item label="预算名称" required>
        <el-input v-model="formData.budgetName" placeholder="例如 2026年12月积分预算" />
      </el-form-item>
      <el-form-item label="统计周期" required>
        <el-select v-model="formData.periodType" class="!w-full">
          <el-option label="按月 (MONTHLY)" value="MONTHLY" />
          <el-option label="按季 (QUARTERLY)" value="QUARTERLY" />
          <el-option label="按年 (YEARLY)" value="YEARLY" />
          <el-option label="自定义 (CUSTOM)" value="CUSTOM" />
        </el-select>
      </el-form-item>
      <el-form-item label="周期标识" required>
        <el-input v-model="formData.periodKey" placeholder="如 2026-12" />
      </el-form-item>
      <el-form-item label="开始时间" required>
        <el-date-picker
          v-model="formData.startTime"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          class="!w-full"
        />
      </el-form-item>
      <el-form-item label="结束时间" required>
        <el-date-picker
          v-model="formData.endTime"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          class="!w-full"
        />
      </el-form-item>
      <el-form-item label="总额度(积分)" required>
        <el-input-number v-model="formData.totalBudget" :min="1" class="!w-full" />
      </el-form-item>
      <el-form-item label="预警阈值(%)" required>
        <el-input-number
          v-model="formData.warnThresholdPercent"
          :min="1"
          :max="100"
          class="!w-full"
        />
      </el-form-item>
      <el-form-item label="超预算策略" required>
        <el-radio-group v-model="formData.exceedPolicy">
          <el-radio value="WARN_AND_RECORD">预警并记录（不阻断交易）</el-radio>
          <el-radio value="BLOCK">硬阻断（拦截新发放）</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" type="textarea" :rows="2" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
    </template>
  </Dialog>

  <ManualAdjustDialog ref="manualAdjustRef" @success="getList" />
  <ReconcileDialog ref="reconcileRef" />
</template>

<script lang="ts" setup>
import { ElMessage } from 'element-plus'
import * as PointV2Api from '@/api/member/point/v2'
import type { PointBudgetVO } from '@/api/member/point/v2'
import ManualAdjustDialog from '../components/ManualAdjustDialog.vue'
import ReconcileDialog from '../components/ReconcileDialog.vue'

defineOptions({ name: 'MemberPointBudget' })

const loading = ref(false)
const saving = ref(false)
const formVisible = ref(false)
const total = ref(0)
const list = ref<PointBudgetVO[]>([])
const manualAdjustRef = ref<InstanceType<typeof ManualAdjustDialog>>()
const reconcileRef = ref<InstanceType<typeof ReconcileDialog>>()

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  periodType: undefined as string | undefined,
  periodKey: undefined as string | undefined
})

const formData = reactive<PointBudgetVO>({
  id: undefined,
  budgetName: '',
  periodType: 'MONTHLY',
  periodKey: '',
  startTime: '',
  endTime: '',
  totalBudget: 100000,
  warnThresholdPercent: 80,
  exceedPolicy: 'WARN_AND_RECORD',
  status: 0,
  remark: ''
})

const calcPercent = (used?: number, totalVal?: number) => {
  if (!totalVal || totalVal <= 0) return 0
  return Math.min(100, Math.round(((used || 0) * 100) / totalVal))
}

const calcStatus = (row: PointBudgetVO) => {
  if ((row.usedBudget || 0) > row.totalBudget) return 'exception'
  if (row.warnTriggered) return 'warning'
  return 'success'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await PointV2Api.getBudgetPage(queryParams)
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

const openForm = (row?: PointBudgetVO) => {
  if (row) {
    Object.assign(formData, row)
  } else {
    Object.assign(formData, {
      id: undefined,
      budgetName: '',
      periodType: 'MONTHLY',
      periodKey: '',
      startTime: '',
      endTime: '',
      totalBudget: 100000,
      warnThresholdPercent: 80,
      exceedPolicy: 'WARN_AND_RECORD',
      status: 0,
      remark: ''
    })
  }
  formVisible.value = true
}

const submitForm = async () => {
  saving.value = true
  try {
    if (formData.id) {
      await PointV2Api.updateBudget(formData)
    } else {
      await PointV2Api.createBudget(formData)
    }
    ElMessage.success('预算配置保存成功')
    formVisible.value = false
    getList()
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row: PointBudgetVO) => {
  if (!row.id) return
  const nextStatus = row.status === 0 ? 1 : 0
  await PointV2Api.updateBudgetStatus(row.id, nextStatus)
  ElMessage.success(nextStatus === 0 ? '已启用预算' : '已停用预算')
  getList()
}

onMounted(() => {
  getList()
})
</script>
