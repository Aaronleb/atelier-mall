<template>
  <ContentWrap>
    <el-form
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="88px"
      class="-mb-15px"
    >
      <el-form-item label="推荐人ID" prop="referrerUserId">
        <el-input
          v-model="queryParams.referrerUserId"
          placeholder="请输入推荐人ID"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="被推荐人ID" prop="inviteeUserId">
        <el-input
          v-model="queryParams.inviteeUserId"
          placeholder="请输入被推荐人ID"
          clearable
          class="!w-200px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部状态" clearable class="!w-200px">
          <el-option label="已关联待首购" value="BOUND_WAIT_FIRST_ORDER" />
          <el-option label="已发放推荐积分" value="REWARDED" />
          <el-option label="退款已撤销扣回" value="REVOKED" />
          <el-option label="已拦截无效" value="REJECTED" />
        </el-select>
      </el-form-item>
      <el-form-item label="推荐入口码" prop="entryCode">
        <el-input
          v-model="queryParams.entryCode"
          placeholder="例如 REF1001"
          clearable
          class="!w-180px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          v-hasPermi="['trade:referral:export']"
        >
          <Icon icon="ep:download" class="mr-5px" />导出 Excel
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe show-overflow-tooltip>
      <el-table-column label="编号" prop="id" width="70" />
      <el-table-column label="推荐人" min-width="130">
        <template #default="{ row }">
          <div>ID: {{ row.referrerUserId }}</div>
          <div class="text-xs text-gray-500">{{ row.referrerNickname || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="被推荐人" min-width="130">
        <template #default="{ row }">
          <div>ID: {{ row.inviteeUserId }}</div>
          <div class="text-xs text-gray-500">{{ row.inviteeNickname || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="入口码" prop="entryCode" width="110" />
      <el-table-column label="状态" width="140">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ row.statusName || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="有效首购订单" min-width="130">
        <template #default="{ row }">
          <div v-if="row.firstOrderId">订单 #{{ row.firstOrderId }}</div>
          <div v-if="row.firstOrderPayPrice" class="text-xs text-gray-500"
            >实付 ￥{{ (row.firstOrderPayPrice / 100).toFixed(2) }}</div
          >
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="奖励积分" prop="rewardPoint" width="95" />
      <el-table-column label="规则版本" prop="ruleVersion" width="90" />
      <el-table-column label="备注/说明" prop="remark" min-width="180" />
      <el-table-column label="建立时间" prop="createTime" :formatter="dateFormatter" width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="openRebind(row)"
            v-hasPermi="['trade:referral:rebind']"
          >
            异常改绑
          </el-button>
          <el-button link type="info" @click="openAuditDrawer(row)"> 改绑审计 </el-button>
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

  <!-- 异常改绑弹窗 -->
  <el-dialog v-model="rebindDialog.visible" title="推荐关系异常改绑（审计留痕）" width="460px">
    <el-form :model="rebindDialog.form" label-width="100px">
      <el-form-item label="推荐记录ID">{{ rebindDialog.form.id }}</el-form-item>
      <el-form-item label="原推荐人ID">{{ rebindDialog.oldReferrerUserId }}</el-form-item>
      <el-form-item label="新推荐人ID" required>
        <el-input-number v-model="rebindDialog.form.newReferrerUserId" :min="1" class="!w-full" />
      </el-form-item>
      <el-form-item label="改绑原因" required>
        <el-input
          v-model="rebindDialog.form.reason"
          type="textarea"
          :rows="3"
          placeholder="请输入改绑原因（必填，永久留痕）"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="rebindDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="rebindDialog.loading" @click="submitRebind"
        >确认改绑</el-button
      >
    </template>
  </el-dialog>

  <!-- 改绑审计抽屉 -->
  <el-drawer v-model="auditDrawer.visible" title="异常改绑审计历史" size="640px">
    <el-table v-loading="auditDrawer.loading" :data="auditDrawer.list" stripe>
      <el-table-column label="原推荐人" prop="oldReferrerUserId" width="90" />
      <el-table-column label="新推荐人" prop="newReferrerUserId" width="90" />
      <el-table-column label="原因" prop="reason" min-width="180" />
      <el-table-column label="操作人" prop="operator" width="90" />
      <el-table-column label="时间" prop="createTime" :formatter="dateFormatter" width="160" />
    </el-table>
  </el-drawer>
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import * as ReferralApi from '@/api/mall/trade/referral'

defineOptions({ name: 'TradeMemberReferral' })

const message = useMessage()
const loading = ref(true)
const total = ref(0)
const list = ref<ReferralApi.TradeReferralVO[]>([])
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  referrerUserId: undefined,
  inviteeUserId: undefined,
  status: undefined,
  entryCode: undefined
})

const rebindDialog = reactive({
  visible: false,
  loading: false,
  oldReferrerUserId: 0,
  form: { id: 0, newReferrerUserId: 1, reason: '' }
})

const auditDrawer = reactive({
  visible: false,
  loading: false,
  list: [] as any[]
})

const statusTagType = (status: string) => {
  if (status === 'REWARDED') return 'success'
  if (status === 'REVOKED' || status === 'REJECTED') return 'danger'
  return 'warning'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await ReferralApi.getReferralPage(queryParams)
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

const handleExport = async () => {
  const data = await ReferralApi.exportReferralExcel(queryParams)
  download.excel(data, '普通会员积分推荐记录.xls')
}

const openRebind = (row: ReferralApi.TradeReferralVO) => {
  rebindDialog.oldReferrerUserId = row.referrerUserId
  rebindDialog.form.id = row.id
  rebindDialog.form.newReferrerUserId = row.referrerUserId
  rebindDialog.form.reason = ''
  rebindDialog.visible = true
}

const submitRebind = async () => {
  if (!rebindDialog.form.reason.trim()) {
    message.warning('请填写改绑原因')
    return
  }
  rebindDialog.loading = true
  try {
    await ReferralApi.rebindReferral(rebindDialog.form)
    message.success('异常改绑已完成并写入审计')
    rebindDialog.visible = false
    await getList()
  } finally {
    rebindDialog.loading = false
  }
}

const openAuditDrawer = async (row: ReferralApi.TradeReferralVO) => {
  auditDrawer.visible = true
  auditDrawer.loading = true
  try {
    const data = await ReferralApi.getReferralAuditPage({
      pageNo: 1,
      pageSize: 50,
      referralId: row.id
    })
    auditDrawer.list = data.list || []
  } finally {
    auditDrawer.loading = false
  }
}

onMounted(() => {
  getList()
})
</script>
