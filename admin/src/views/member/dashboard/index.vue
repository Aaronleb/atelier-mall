<template>
  <div v-loading="loading">
    <el-row :gutter="16">
      <el-col :span="6"
        ><el-card shadow="never"
          ><div class="kpi-title">会员总数</div
          ><div class="kpi-value">{{ stats.memberCount || 0 }}</div></el-card
        ></el-col
      >
      <el-col :span="6"
        ><el-card shadow="never"
          ><div class="kpi-title">近 7 天新增</div
          ><div class="kpi-value">{{ stats.newMembers7d || 0 }}</div></el-card
        ></el-col
      >
      <el-col :span="6"
        ><el-card shadow="never"
          ><div class="kpi-title">已完善画像</div
          ><div class="kpi-value">{{ stats.profileAnsweredMembers || 0 }}</div></el-card
        ></el-col
      >
      <el-col :span="6"
        ><el-card shadow="never"
          ><div class="kpi-title">企微已关联</div
          ><div class="kpi-value">{{ stats.wecomLinkedMembers || 0 }}</div></el-card
        ></el-col
      >
    </el-row>

    <el-card class="mt-16px" shadow="never" header="来源渠道分布（PRD F03）">
      <el-table :data="stats.bySource || []">
        <el-table-column label="来源" prop="sourceName" />
        <el-table-column label="会员数" prop="count" width="140" />
        <el-table-column label="占比" width="160">
          <template #default="{ row }">
            {{ stats.memberCount ? Math.round((row.count / stats.memberCount) * 100) : 0 }}%
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="mt-16px" shadow="never" header="客户运营指标">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="标签总数">{{ stats.tagCount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="画像完成率">
          {{
            stats.memberCount
              ? Math.round(((stats.profileAnsweredMembers || 0) / stats.memberCount) * 100)
              : 0
          }}%
        </el-descriptions-item>
        <el-descriptions-item label="企微关联率">
          {{
            stats.memberCount
              ? Math.round(((stats.wecomLinkedMembers || 0) / stats.memberCount) * 100)
              : 0
          }}%
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { getArchiveStatistics } from '@/api/member/archive'
defineOptions({ name: 'MemberDashboard' })
const loading = ref(false)
const stats = ref<any>({})
onMounted(async () => {
  loading.value = true
  try {
    stats.value = (await getArchiveStatistics()) || {}
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.kpi-title {
  font-size: 13px;
  color: #909399;
}

.kpi-value {
  margin-top: 8px;
  font-size: 28px;
  font-weight: 700;
  color: #16312b;
}
</style>
