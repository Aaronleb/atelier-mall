<template>
  <Dialog v-model="dialogVisible" title="积分账户与流水对账核查" width="760px">
    <div class="mb-16px flex items-center gap-12px">
      <el-input-number
        v-model="filterUserId"
        :min="1"
        :precision="0"
        controls-position="right"
        placeholder="留空则全量核对，或输入会员ID"
        class="!w-240px"
      />
      <el-button type="primary" :loading="loading" @click="runReconcile"> 立即执行对账 </el-button>
    </div>

    <div v-if="report" class="mb-16px">
      <el-alert
        :type="report.diffUserCount === 0 ? 'success' : 'error'"
        :closable="false"
        show-icon
        :title="
          report.diffUserCount === 0
            ? `对账通过：已核对 ${report.checkedUserCount} 个会员账户，差异账户数为 0`
            : `发现异常：已核对 ${report.checkedUserCount} 个账户，存在 ${report.diffUserCount} 个余额与流水不一致账户`
        "
      />
      <el-descriptions :column="3" border class="mt-12px">
        <el-descriptions-item label="核对账户数">{{
          report.checkedUserCount
        }}</el-descriptions-item>
        <el-descriptions-item label="差异账户数">
          <el-tag :type="report.diffUserCount === 0 ? 'success' : 'danger'">
            {{ report.diffUserCount }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="对账时间">{{ report.reconcileTime }}</el-descriptions-item>
        <el-descriptions-item label="账户余额汇总">{{
          report.totalUserPoint
        }}</el-descriptions-item>
        <el-descriptions-item label="流水变动汇总">{{
          report.totalRecordPoint
        }}</el-descriptions-item>
        <el-descriptions-item label="待补扣差额">
          {{ report.pendingDeficitCount }} 笔（共 {{ report.pendingDeficitTotalPoint }} 积分）
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <el-table v-if="report && report.diffList.length > 0" :data="report.diffList" border>
      <el-table-column label="会员编号" prop="userId" width="110" align="center" />
      <el-table-column label="会员昵称" prop="nickname" min-width="140" />
      <el-table-column label="账户余额" prop="userPoint" width="120" align="center" />
      <el-table-column label="流水汇总" prop="recordSumPoint" width="120" align="center" />
      <el-table-column label="差额" prop="diffPoint" width="120" align="center">
        <template #default="{ row }">
          <el-tag type="danger">{{ row.diffPoint }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
  </Dialog>
</template>

<script lang="ts" setup>
import * as PointV2Api from '@/api/member/point/v2'
import type { PointReconcileRespVO } from '@/api/member/point/v2'

defineOptions({ name: 'ReconcileDialog' })

const dialogVisible = ref(false)
const loading = ref(false)
const filterUserId = ref<number | undefined>(undefined)
const report = ref<PointReconcileRespVO | null>(null)

const runReconcile = async () => {
  loading.value = true
  try {
    report.value = await PointV2Api.reconcilePoints(filterUserId.value)
  } finally {
    loading.value = false
  }
}

const open = (userId?: number) => {
  filterUserId.value = userId
  dialogVisible.value = true
  runReconcile()
}

defineExpose({ open })
</script>
