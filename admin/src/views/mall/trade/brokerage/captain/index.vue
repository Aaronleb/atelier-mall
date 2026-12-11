<template>
  <ContentWrap>
    <el-form
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="80px"
      class="-mb-15px"
    >
      <el-form-item label="会员ID" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入会员ID"
          clearable
          class="!w-180px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核状态" prop="applyStatus">
        <el-select
          v-model="queryParams.applyStatus"
          placeholder="全部状态"
          clearable
          class="!w-180px"
        >
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
          <el-option label="已停用" value="DISABLED" />
        </el-select>
      </el-form-item>
      <el-form-item label="真实姓名" prop="realName">
        <el-input
          v-model="queryParams.realName"
          placeholder="请输入姓名"
          clearable
          class="!w-180px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe show-overflow-tooltip>
      <el-table-column label="申请ID" prop="id" width="75" />
      <el-table-column label="申请人" min-width="140">
        <template #default="{ row }">
          <div>会员ID: {{ row.userId }}</div>
          <div class="text-xs text-gray-500"
            >{{ row.userNickname || '-' }} {{ row.userMobile || '' }}</div
          >
        </template>
      </el-table-column>
      <el-table-column label="真实姓名" prop="realName" width="110" />
      <el-table-column label="联系方式" prop="contactInfo" width="140" />
      <el-table-column label="申请说明" prop="applyReason" min-width="160" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.applyStatus)">{{
            row.statusName || row.applyStatus
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核信息" min-width="180">
        <template #default="{ row }">
          <div v-if="row.auditor">审核人: {{ row.auditor }}</div>
          <div v-if="row.auditReason" class="text-xs text-gray-500"
            >原因: {{ row.auditReason }}</div
          >
        </template>
      </el-table-column>
      <el-table-column label="申请时间" prop="createTime" :formatter="dateFormatter" width="170" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <template v-if="row.applyStatus === 'PENDING'">
            <el-button
              link
              type="success"
              @click="openAudit(row, 'APPROVED')"
              v-hasPermi="['trade:captain-apply:audit']"
              >通过</el-button
            >
            <el-button
              link
              type="danger"
              @click="openAudit(row, 'REJECTED')"
              v-hasPermi="['trade:captain-apply:audit']"
              >驳回</el-button
            >
          </template>
          <el-button
            v-if="row.applyStatus === 'APPROVED'"
            link
            type="warning"
            @click="openAudit(row, 'DISABLED')"
            v-hasPermi="['trade:captain-apply:audit']"
          >
            停用资格
          </el-button>
          <el-button
            v-if="row.applyStatus === 'DISABLED'"
            link
            type="primary"
            @click="openAudit(row, 'APPROVED')"
            v-hasPermi="['trade:captain-apply:audit']"
          >
            恢复资格
          </el-button>
          <el-button link type="info" @click="openLogs(row)">审核日志</el-button>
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

  <!-- 审核/停用弹窗 -->
  <el-dialog v-model="auditDialog.visible" :title="auditDialog.title" width="440px">
    <el-form label-width="90px">
      <el-form-item label="申请人"
        >{{ auditDialog.row?.realName }} (ID: {{ auditDialog.row?.userId }})</el-form-item
      >
      <el-form-item label="操作原因" :required="auditDialog.targetStatus !== 'APPROVED'">
        <el-input
          v-model="auditDialog.reason"
          type="textarea"
          :rows="3"
          placeholder="请输入审核/驳回/停用原因"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="auditDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="auditDialog.loading" @click="submitAudit"
        >确认执行</el-button
      >
    </template>
  </el-dialog>

  <!-- 审核日志抽屉 -->
  <el-drawer v-model="logDrawer.visible" title="团长身份变更日志" size="560px">
    <el-table v-loading="logDrawer.loading" :data="logDrawer.list" stripe>
      <el-table-column label="变更前" prop="beforeStatus" width="100" />
      <el-table-column label="变更后" prop="afterStatus" width="100" />
      <el-table-column label="原因" prop="reason" min-width="150" />
      <el-table-column label="操作人" prop="operator" width="90" />
      <el-table-column label="时间" prop="createTime" :formatter="dateFormatter" width="160" />
    </el-table>
  </el-drawer>
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as CaptainApi from '@/api/mall/trade/brokerage/captain'

defineOptions({ name: 'TradeCaptainApply' })

const message = useMessage()
const loading = ref(true)
const total = ref(0)
const list = ref<CaptainApi.CaptainApplyVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  userId: undefined,
  applyStatus: undefined,
  realName: undefined
})

const auditDialog = reactive({
  visible: false,
  loading: false,
  title: '',
  row: null as CaptainApi.CaptainApplyVO | null,
  targetStatus: 'APPROVED' as 'APPROVED' | 'REJECTED' | 'DISABLED',
  reason: ''
})

const logDrawer = reactive({
  visible: false,
  loading: false,
  list: [] as any[]
})

const statusTagType = (status: string) => {
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'danger'
  if (status === 'DISABLED') return 'info'
  return 'warning'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await CaptainApi.getCaptainApplyPage(queryParams)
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
  queryFormRef.value?.resetFields()
  handleQuery()
}

const openAudit = (
  row: CaptainApi.CaptainApplyVO,
  targetStatus: 'APPROVED' | 'REJECTED' | 'DISABLED'
) => {
  auditDialog.row = row
  auditDialog.targetStatus = targetStatus
  auditDialog.reason = ''
  auditDialog.title =
    targetStatus === 'APPROVED'
      ? '通过/恢复团长资格'
      : targetStatus === 'REJECTED'
        ? '驳回团长申请'
        : '停用团长资格'
  auditDialog.visible = true
}

const submitAudit = async () => {
  if (!auditDialog.row) return
  if (auditDialog.targetStatus !== 'APPROVED' && !auditDialog.reason.trim()) {
    message.warning('请填写驳回或停用原因')
    return
  }
  auditDialog.loading = true
  try {
    await CaptainApi.auditCaptainApply({
      id: auditDialog.row.id,
      targetStatus: auditDialog.targetStatus,
      auditReason: auditDialog.reason.trim(),
      version: auditDialog.row.version
    })
    message.success('操作成功')
    auditDialog.visible = false
    await getList()
  } finally {
    auditDialog.loading = false
  }
}

const openLogs = async (row: CaptainApi.CaptainApplyVO) => {
  logDrawer.visible = true
  logDrawer.loading = true
  try {
    logDrawer.list = (await CaptainApi.getCaptainApplyLogs(row.id)) || []
  } finally {
    logDrawer.loading = false
  }
}

onMounted(() => {
  getList()
})
</script>
