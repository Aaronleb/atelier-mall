<template>
  <ContentWrap>
    <el-alert
      title="第三方标签/私域平台同步日志（V2 FR-032）：仅同步甲方确认且用户授权的原始资料字段；第三方失败不阻断商城资料保存与购物。未配置外部真实地址时如实标记 EXTERNAL_NOT_CONFIGURED，不伪造成功。"
      type="info"
      :closable="false"
      class="mb-15px"
    />
    <el-form :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="会员编号">
        <el-input
          v-model="queryParams.userId"
          class="!w-160px"
          clearable
          placeholder="会员 ID"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="同步状态">
        <el-select v-model="queryParams.syncStatus" class="!w-210px" clearable placeholder="全部">
          <el-option label="同步成功 (SUCCESS)" value="SUCCESS" />
          <el-option
            label="未配置外部平台 (EXTERNAL_NOT_CONFIGURED)"
            value="EXTERNAL_NOT_CONFIGURED"
          />
          <el-option label="可重试失败 (RETRYABLE_FAILED)" value="RETRYABLE_FAILED" />
          <el-option label="不可重试失败 (NON_RETRYABLE_FAILED)" value="NON_RETRYABLE_FAILED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button type="primary" @click="openResyncDialog">按会员手工补同步</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="日志编号" prop="id" width="90" />
      <el-table-column label="会员脱敏标识" prop="maskedUserKey" min-width="160" />
      <el-table-column label="业务事件" prop="bizEvent" width="140" />
      <el-table-column label="字段版本" prop="fieldVersion" width="90" />
      <el-table-column label="同步状态" width="210">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.syncStatus)">{{ row.syncStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="可重试" width="80">
        <template #default="{ row }">
          <el-tag :type="row.retryable ? 'warning' : 'info'" size="small">
            {{ row.retryable ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="重试次数" prop="retryCount" width="90" />
      <el-table-column
        label="字段摘要"
        prop="payloadSummary"
        min-width="180"
        show-overflow-tooltip
      />
      <el-table-column label="异常原因" prop="errorMsg" min-width="220" show-overflow-tooltip />
      <el-table-column
        label="最近同步时间"
        prop="lastSyncTime"
        width="170"
        :formatter="dateFormatter"
      />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.retryable" type="primary" link @click="handleRetry(row)">
            手工重试
          </el-button>
          <el-button type="warning" link @click="handleResync(row.userId)">补同步</el-button>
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
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as SyncApi from '@/api/member/thirdPartySync'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'MemberThirdPartySync' })

const loading = ref(false)
const list = ref<SyncApi.ThirdPartySyncLogVO[]>([])
const total = ref(0)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  userId: undefined as number | undefined,
  syncStatus: undefined as string | undefined
})

const statusTagType = (status?: string) => {
  if (status === 'SUCCESS') return 'success'
  if (status === 'NON_RETRYABLE_FAILED') return 'danger'
  if (status === 'RETRYABLE_FAILED' || status === 'EXTERNAL_NOT_CONFIGURED') return 'warning'
  return 'info'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await SyncApi.getThirdPartySyncPage(queryParams)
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

const handleRetry = async (row: SyncApi.ThirdPartySyncLogVO) => {
  await ElMessageBox.confirm(`确认对日志 #${row.id} 执行手工重试？`, '提示', { type: 'warning' })
  await SyncApi.retryThirdPartySync(row.id)
  ElMessage.success('已触发重试，请查看最新同步状态')
  await getList()
}

const handleResync = async (userId: number) => {
  await ElMessageBox.confirm(`确认为会员 #${userId} 发起补同步？`, '提示', { type: 'warning' })
  await SyncApi.manualResyncUser(userId)
  ElMessage.success('已发起补同步')
  await getList()
}

const openResyncDialog = async () => {
  const { value } = await ElMessageBox.prompt(
    '请输入需要手工补同步的会员编号 (userId)',
    '手工补同步',
    {
      confirmButtonText: '确认补同步',
      cancelButtonText: '取消',
      inputPattern: /^\d+$/,
      inputErrorMessage: '请输入有效的数字会员编号'
    }
  )
  await SyncApi.manualResyncUser(Number(value))
  ElMessage.success('补同步任务已执行')
  await getList()
}

onMounted(() => {
  getList()
})
</script>
