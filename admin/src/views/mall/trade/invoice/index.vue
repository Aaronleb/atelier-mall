<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="订单编号" prop="orderId">
        <el-input
          v-model="queryParams.orderId"
          class="!w-200px"
          clearable
          placeholder="请输入订单编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-160px" clearable placeholder="全部">
          <el-option label="待开票" :value="0" />
          <el-option label="已开票" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="80" />
      <el-table-column label="订单编号" prop="orderId" width="100" />
      <el-table-column label="发票抬头" prop="title" min-width="180" show-overflow-tooltip />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">
          <el-tag :type="row.type === 2 ? 'warning' : 'info'">{{ row.type === 2 ? '企业' : '个人' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="税号" prop="taxNo" min-width="180" show-overflow-tooltip />
      <el-table-column label="金额" width="110">
        <template #default="{ row }">￥{{ fenToYuan(row.amount) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="warning">待开票</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已开票</el-tag>
          <el-tag v-else type="danger">已驳回</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" prop="createTime" :formatter="dateFormatter" width="170" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="primary" link @click="openIssue(row)">开票</el-button>
          <el-button v-if="row.status === 0" type="danger" link @click="openReject(row)">驳回</el-button>
          <el-link v-if="row.fileUrl" type="primary" :href="row.fileUrl" target="_blank">发票文件</el-link>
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

  <el-dialog v-model="issueVisible" title="发票开票" width="520px">
    <el-form label-width="90px">
      <el-form-item label="发票文件">
        <el-input v-model="issueForm.fileUrl" placeholder="请输入发票文件 URL（PDF/图片）" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="issueForm.remark" type="textarea" :rows="2" placeholder="可选" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="issueVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submitIssue">确认开票</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="rejectVisible" title="驳回发票申请" width="520px">
    <el-form label-width="90px">
      <el-form-item label="驳回原因">
        <el-input v-model="rejectForm.remark" type="textarea" :rows="3" placeholder="请填写驳回原因" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="rejectVisible = false">取消</el-button>
      <el-button type="danger" :loading="submitting" @click="submitReject">确认驳回</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
  import * as InvoiceApi from '@/api/mall/trade/invoice'
  import { dateFormatter } from '@/utils/formatTime'
  import { fenToYuan } from '@/utils'
  import { ElMessage } from 'element-plus'

  defineOptions({ name: 'TradeInvoice' })

  const loading = ref(false)
  const list = ref<InvoiceApi.InvoiceVO[]>([])
  const total = ref(0)
  const queryParams = reactive({
    pageNo: 1,
    pageSize: 10,
    orderId: undefined as number | undefined,
    status: undefined as number | undefined,
  })

  const getList = async () => {
    loading.value = true
    try {
      const data = await InvoiceApi.getInvoicePage(queryParams)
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
    queryParams.orderId = undefined
    queryParams.status = undefined
    handleQuery()
  }

  const submitting = ref(false)
  const issueVisible = ref(false)
  const rejectVisible = ref(false)
  const issueForm = reactive({ id: 0, fileUrl: '', remark: '' })
  const rejectForm = reactive({ id: 0, remark: '' })

  const openIssue = (row: InvoiceApi.InvoiceVO) => {
    issueForm.id = row.id as number
    issueForm.fileUrl = ''
    issueForm.remark = ''
    issueVisible.value = true
  }

  const submitIssue = async () => {
    submitting.value = true
    try {
      await InvoiceApi.issueInvoice({ ...issueForm })
      ElMessage.success('开票成功')
      issueVisible.value = false
      await getList()
    } finally {
      submitting.value = false
    }
  }

  const openReject = (row: InvoiceApi.InvoiceVO) => {
    rejectForm.id = row.id as number
    rejectForm.remark = ''
    rejectVisible.value = true
  }

  const submitReject = async () => {
    if (!rejectForm.remark.trim()) {
      ElMessage.warning('请填写驳回原因')
      return
    }
    submitting.value = true
    try {
      await InvoiceApi.rejectInvoice({ ...rejectForm })
      ElMessage.success('已驳回')
      rejectVisible.value = false
      await getList()
    } finally {
      submitting.value = false
    }
  }

  onMounted(() => {
    getList()
  })
</script>
