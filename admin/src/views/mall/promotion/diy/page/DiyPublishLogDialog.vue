<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="960px">
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column
        label="时间"
        align="center"
        prop="createTime"
        :formatter="dateFormatter"
        width="165px"
      />
      <el-table-column label="动作" align="center" prop="actionType" width="100px">
        <template #default="scope">
          <el-tag :type="scope.row.actionType === 'PUBLISH' ? 'primary' : 'info'">
            {{ scope.row.actionType === 'PUBLISH' ? '发布上线' : '保存草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="operatorName" width="110px" />
      <el-table-column label="线上版本" align="center" prop="publishedVersion" width="90px">
        <template #default="scope">v{{ scope.row.publishedVersion ?? 0 }}</template>
      </el-table-column>
      <el-table-column label="目标校验" align="center" prop="targetCheckPassed" width="95px">
        <template #default="scope">
          <el-tag :type="scope.row.targetCheckPassed ? 'success' : 'danger'">
            {{ scope.row.targetCheckPassed ? '通过' : '未通过' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="结果" align="center" prop="publishStatus" width="90px">
        <template #default="scope">
          <el-tag :type="scope.row.publishStatus === 'SUCCESS' ? 'success' : 'danger'">
            {{ scope.row.publishStatus === 'SUCCESS' ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="变更前摘要" align="left" prop="beforeSummary" min-width="150px" />
      <el-table-column label="变更后摘要" align="left" prop="afterSummary" min-width="150px" />
      <el-table-column label="校验/失败详情" align="left" min-width="180px">
        <template #default="scope">
          {{ scope.row.failReason || scope.row.targetCheckDetail || '-' }}
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </Dialog>
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as DiyPageApi from '@/api/mall/promotion/diy/page'

defineOptions({ name: 'DiyPublishLogDialog' })

const dialogVisible = ref(false)
const dialogTitle = ref('发布审计记录')
const loading = ref(false)
const list = ref<DiyPageApi.DiyPublishLogVO[]>([])
const total = ref(0)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  pageId: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await DiyPageApi.getDiyPublishLogPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const open = async (pageId: number, pageName?: string) => {
  queryParams.pageId = pageId
  queryParams.pageNo = 1
  dialogTitle.value = pageName ? `发布审计记录 - ${pageName}` : '发布审计记录'
  dialogVisible.value = true
  await getList()
}

defineExpose({ open })
</script>
