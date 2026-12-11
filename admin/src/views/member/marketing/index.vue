<template>
  <el-tabs v-model="activeTab">
    <el-tab-pane label="营销计划" name="plan">
      <ContentWrap>
        <el-form :inline="true" :model="queryParams" class="-mb-15px">
          <el-form-item label="计划名称">
            <el-input
              v-model="queryParams.name"
              class="!w-200px"
              clearable
              placeholder="请输入"
              @keyup.enter="getList"
            />
          </el-form-item>
          <el-form-item>
            <el-button @click="getList"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
            <el-button type="primary" @click="openForm()"
              ><Icon icon="ep:plus" class="mr-5px" />新建计划</el-button
            >
            <el-upload :show-file-list="false" :http-request="handleImport" accept=".xlsx,.xls">
              <el-button><Icon icon="ep:upload" class="mr-5px" />Excel 导入</el-button>
            </el-upload>
          </el-form-item>
        </el-form>
      </ContentWrap>

      <ContentWrap>
        <el-table v-loading="loading" :data="list">
          <el-table-column label="日期" prop="planDate" width="120" />
          <el-table-column label="计划名称" prop="name" min-width="180" />
          <el-table-column label="目标标签" min-width="160">
            <template #default="{ row }">
              <el-tag v-for="name in row.targetTagNames" :key="name" size="small" class="mr-6px">{{
                name
              }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="触达方式" prop="channel" width="110" />
          <el-table-column label="负责人" prop="owner" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'warning' : 'info'">
                {{ row.status === 2 ? '已执行' : row.status === 1 ? '已就绪' : '草稿' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handlePreview(row)">预览人群</el-button>
              <el-button link type="primary" @click="handleExecute(row)">执行</el-button>
              <el-button link type="primary" @click="openForm(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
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
    </el-tab-pane>

    <el-tab-pane label="执行记录" name="record" lazy>
      <ContentWrap>
        <el-table v-loading="recordLoading" :data="records">
          <el-table-column label="编号" prop="id" width="80" />
          <el-table-column label="计划编号" prop="planId" width="100" />
          <el-table-column label="目标人群数" prop="audienceCount" width="110" />
          <el-table-column label="触达人数" prop="sentCount" width="100" />
          <el-table-column label="反馈人数" prop="feedbackCount" width="100" />
          <el-table-column label="领券人数" prop="couponTakeCount" width="100" />
          <el-table-column label="成交订单" prop="orderCount" width="100" />
          <el-table-column label="执行时间" prop="executedAt" width="180" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button link type="primary" @click="openRecord(row)">回填结果</el-button>
            </template>
          </el-table-column>
        </el-table>
        <Pagination
          :total="recordTotal"
          v-model:page="recordParams.pageNo"
          v-model:limit="recordParams.pageSize"
          @pagination="getRecords"
        />
      </ContentWrap>
    </el-tab-pane>
  </el-tabs>

  <el-dialog v-model="formVisible" :title="form.id ? '编辑计划' : '新建计划'" width="600px">
    <el-form label-width="90px">
      <el-form-item label="计划名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="计划日期">
        <el-date-picker v-model="form.planDate" type="date" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item label="目标标签">
        <el-select v-model="form.targetTagIds" multiple class="w-full">
          <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="触达方式"
        ><el-input v-model="form.channel" placeholder="企微群发 / 一对一 / 短信"
      /></el-form-item>
      <el-form-item label="商品"><el-input v-model="form.goods" /></el-form-item>
      <el-form-item label="权益"><el-input v-model="form.benefit" /></el-form-item>
      <el-form-item label="负责人"><el-input v-model="form.owner" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">草稿</el-radio>
          <el-radio :value="1">已就绪</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="recordVisible" title="回填执行结果" width="520px">
    <el-form label-width="100px">
      <el-form-item label="实际触达"
        ><el-input-number v-model="recordForm.sentCount" :min="0"
      /></el-form-item>
      <el-form-item label="反馈人数"
        ><el-input-number v-model="recordForm.feedbackCount" :min="0"
      /></el-form-item>
      <el-form-item label="领券人数"
        ><el-input-number v-model="recordForm.couponTakeCount" :min="0"
      /></el-form-item>
      <el-form-item label="成交订单"
        ><el-input-number v-model="recordForm.orderCount" :min="0"
      /></el-form-item>
      <el-form-item label="说明"
        ><el-input v-model="recordForm.remark" type="textarea" :rows="2"
      /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="recordVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRecord">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import * as Api from '@/api/member/marketing'
import * as TagApi from '@/api/member/tag'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'MarketingCalendar' })

const activeTab = ref('plan')
const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const queryParams = reactive({ pageNo: 1, pageSize: 10, name: '' })
const tags = ref<any[]>([])

const getList = async () => {
  loading.value = true
  try {
    const data = await Api.getPlanPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const formVisible = ref(false)
const form = reactive<any>({})
const openForm = (row?: any) => {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, row ? { ...row } : { status: 1, targetTagIds: [] })
  formVisible.value = true
}
const submitForm = async () => {
  if (!form.name || !form.planDate) {
    ElMessage.warning('请填写计划名称与日期')
    return
  }
  if (form.id) {
    await Api.updatePlan(form)
  } else {
    await Api.createPlan(form)
  }
  ElMessage.success('保存成功')
  formVisible.value = false
  await getList()
}
const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除该计划？', '提示', { type: 'warning' })
  await Api.deletePlan(id)
  ElMessage.success('删除成功')
  await getList()
}

const handleImport = async ({ file }: any) => {
  const res = await Api.importPlans(file)
  const data = res || {}
  ElMessage.success('导入成功 ' + (data.successCount || 0) + ' 条')
  if (data.errors?.length) {
    ElMessageBox.alert(data.errors.join('\n'), '部分行未导入', { type: 'warning' })
  }
  await getList()
}

const handlePreview = async (row: any) => {
  const count = await Api.previewAudience({ targetTagIds: row.targetTagIds, matchType: 1 })
  ElMessageBox.alert('预计触达 ' + count + ' 位客户', '人群预览')
}

const handleExecute = async (row: any) => {
  await ElMessageBox.confirm('执行后将保存本次人群快照，确认执行？', '提示', { type: 'warning' })
  await Api.executePlan(row.id)
  ElMessage.success('已执行并记录')
  await getList()
  await getRecords()
}

const recordLoading = ref(false)
const records = ref<any[]>([])
const recordTotal = ref(0)
const recordParams = reactive({ pageNo: 1, pageSize: 10 })
const getRecords = async () => {
  recordLoading.value = true
  try {
    const data = await Api.getRecordPage(recordParams)
    records.value = data.list || []
    recordTotal.value = data.total || 0
  } finally {
    recordLoading.value = false
  }
}

const recordVisible = ref(false)
const recordForm = reactive<any>({})
const openRecord = (row: any) => {
  Object.keys(recordForm).forEach((key) => delete recordForm[key])
  Object.assign(recordForm, { ...row })
  recordVisible.value = true
}
const submitRecord = async () => {
  await Api.updateRecord(recordForm)
  ElMessage.success('已保存')
  recordVisible.value = false
  await getRecords()
}

onMounted(async () => {
  tags.value = (await TagApi.getSimpleTagList()) || []
  await getList()
  await getRecords()
})
</script>
