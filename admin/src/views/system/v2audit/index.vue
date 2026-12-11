<template>
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="76px"
    >
      <el-form-item label="事件类型" prop="eventType">
        <el-select
          v-model="queryParams.eventType"
          placeholder="全部事件"
          clearable
          class="!w-180px"
        >
          <el-option label="越权拦截 (ACCESS_DENIED)" value="ACCESS_DENIED" />
          <el-option label="关键操作 (CRITICAL_OP)" value="CRITICAL_OP" />
        </el-select>
      </el-form-item>
      <el-form-item label="操作账号" prop="username">
        <el-input
          v-model="queryParams.username"
          placeholder="请输入账号名"
          clearable
          @keyup.enter="handleQuery"
          class="!w-200px"
        />
      </el-form-item>
      <el-form-item label="结果状态" prop="resultStatus">
        <el-select
          v-model="queryParams.resultStatus"
          placeholder="全部结果"
          clearable
          class="!w-160px"
        >
          <el-option label="已拦截 (DENIED)" value="DENIED" />
          <el-option label="成功 (SUCCESS)" value="SUCCESS" />
          <el-option label="失败 (FAILED)" value="FAILED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="center" prop="id" width="80px" />
      <el-table-column label="事件类型" align="center" prop="eventType" width="140px">
        <template #default="scope">
          <el-tag :type="scope.row.eventType === 'ACCESS_DENIED' ? 'danger' : 'primary'">
            {{ scope.row.eventType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作账号" align="center" prop="username" width="130px" />
      <el-table-column label="角色标识" align="center" prop="roleCodes" width="160px" />
      <el-table-column label="请求方法" align="center" prop="requestMethod" width="90px" />
      <el-table-column label="目标接口/资源" align="left" prop="requestUrl" min-width="220px" />
      <el-table-column label="结果" align="center" prop="resultStatus" width="100px">
        <template #default="scope">
          <el-tag :type="scope.row.resultStatus === 'DENIED' ? 'danger' : 'success'">
            {{ scope.row.resultStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="说明/原因" align="left" prop="reason" min-width="200px" />
      <el-table-column label="来源 IP" align="center" prop="clientIp" width="130px" />
      <el-table-column
        label="记录时间"
        align="center"
        prop="createTime"
        :formatter="dateFormatter"
        width="170px"
      />
    </el-table>

    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as V2AuditApi from '@/api/system/v2audit'

defineOptions({ name: 'SystemV2AuditLog' })

const loading = ref(false)
const total = ref(0)
const list = ref<V2AuditApi.MallV2AuditLogVO[]>([])

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  eventType: undefined as string | undefined,
  username: undefined as string | undefined,
  resultStatus: undefined as string | undefined
})
const queryFormRef = ref()

const getList = async () => {
  loading.value = true
  try {
    const data = await V2AuditApi.getV2AuditLogPage(queryParams)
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

onMounted(() => {
  getList()
})
</script>
