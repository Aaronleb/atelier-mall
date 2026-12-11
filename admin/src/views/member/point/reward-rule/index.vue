<template>
  <ContentWrap>
    <el-form :model="queryParams" :inline="true" label-width="80px" class="-mb-15px">
      <el-form-item label="场景代码" prop="sceneCode">
        <el-input
          v-model="queryParams.sceneCode"
          placeholder="输入场景代码"
          clearable
          class="!w-200px"
        />
      </el-form-item>
      <el-form-item label="场景名称" prop="sceneName">
        <el-input
          v-model="queryParams.sceneName"
          placeholder="输入场景名称"
          clearable
          class="!w-200px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">搜索</el-button>
        <el-button type="primary" v-hasPermi="['member:point-rule:manage']" @click="openForm()">
          新增奖励规则
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="场景代码" prop="sceneCode" min-width="180" />
      <el-table-column label="场景名称" prop="sceneName" min-width="160" />
      <el-table-column label="奖励积分" prop="rewardPoint" width="100" align="center">
        <template #default="{ row }">
          <el-tag type="success">+{{ row.rewardPoint }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="每人限次" width="100" align="center">
        <template #default="{ row }">
          {{ row.perUserLimit === 0 ? '不限' : row.perUserLimit + ' 次' }}
        </template>
      </el-table-column>
      <el-table-column label="版本" width="80" align="center">
        <template #default="{ row }">v{{ row.version || 1 }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">
            {{ row.status === 0 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="变更审计说明"
        prop="changeAuditRemark"
        min-width="180"
        show-overflow-tooltip
      />
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            v-hasPermi="['member:point-rule:manage']"
            @click="openForm(row)"
          >
            编辑
          </el-button>
          <el-button
            link
            type="warning"
            v-hasPermi="['member:point-rule:manage']"
            @click="toggleStatus(row)"
          >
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

  <Dialog
    v-model="formVisible"
    :title="formData.id ? '编辑奖励规则' : '新增奖励规则'"
    width="540px"
  >
    <el-form :model="formData" label-width="110px">
      <el-form-item label="场景代码" required>
        <el-input
          v-model="formData.sceneCode"
          :disabled="Boolean(formData.id)"
          placeholder="如 TASK_PROFILE_COMPLETE"
        />
      </el-form-item>
      <el-form-item label="场景名称" required>
        <el-input v-model="formData.sceneName" placeholder="如 完善会员档案奖励" />
      </el-form-item>
      <el-form-item label="奖励积分" required>
        <el-input-number v-model="formData.rewardPoint" :min="1" class="!w-full" />
      </el-form-item>
      <el-form-item label="每人限次">
        <el-input-number v-model="formData.perUserLimit" :min="0" class="!w-full" />
      </el-form-item>
      <el-form-item label="可跨场景叠加">
        <el-switch v-model="formData.stackable" />
      </el-form-item>
      <el-form-item label="生效开始">
        <el-date-picker
          v-model="formData.effectiveStartTime"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="留空表示立即生效"
          class="!w-full"
        />
      </el-form-item>
      <el-form-item label="生效结束">
        <el-date-picker
          v-model="formData.effectiveEndTime"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="留空表示长期有效"
          class="!w-full"
        />
      </el-form-item>
      <el-form-item label="变更审计说明">
        <el-input
          v-model="formData.changeAuditRemark"
          type="textarea"
          :rows="2"
          placeholder="记录本次规则变更原因"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { ElMessage } from 'element-plus'
import * as PointV2Api from '@/api/member/point/v2'
import type { PointRewardRuleVO } from '@/api/member/point/v2'

defineOptions({ name: 'MemberPointRewardRule' })

const loading = ref(false)
const saving = ref(false)
const formVisible = ref(false)
const total = ref(0)
const list = ref<PointRewardRuleVO[]>([])

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  sceneCode: undefined as string | undefined,
  sceneName: undefined as string | undefined
})

const formData = reactive<PointRewardRuleVO>({
  id: undefined,
  sceneCode: '',
  sceneName: '',
  rewardPoint: 20,
  perUserLimit: 1,
  stackable: false,
  effectiveStartTime: undefined,
  effectiveEndTime: undefined,
  status: 0,
  changeAuditRemark: ''
})

const getList = async () => {
  loading.value = true
  try {
    const data = await PointV2Api.getRewardRulePage(queryParams)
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

const openForm = (row?: PointRewardRuleVO) => {
  if (row) {
    Object.assign(formData, row)
  } else {
    Object.assign(formData, {
      id: undefined,
      sceneCode: '',
      sceneName: '',
      rewardPoint: 20,
      perUserLimit: 1,
      stackable: false,
      effectiveStartTime: undefined,
      effectiveEndTime: undefined,
      status: 0,
      changeAuditRemark: ''
    })
  }
  formVisible.value = true
}

const submitForm = async () => {
  saving.value = true
  try {
    if (formData.id) {
      await PointV2Api.updateRewardRule(formData)
    } else {
      await PointV2Api.createRewardRule(formData)
    }
    ElMessage.success('积分奖励规则保存成功')
    formVisible.value = false
    getList()
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row: PointRewardRuleVO) => {
  if (!row.id) return
  const nextStatus = row.status === 0 ? 1 : 0
  await PointV2Api.updateRewardRuleStatus(row.id, nextStatus)
  ElMessage.success(nextStatus === 0 ? '已启用规则' : '已停用规则')
  getList()
}

onMounted(() => {
  getList()
})
</script>
