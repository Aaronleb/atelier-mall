<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="来源名称">
        <el-input
          v-model="queryParams.name"
          class="!w-200px"
          clearable
          placeholder="请输入来源名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.type" class="!w-180px" clearable placeholder="全部">
          <el-option
            v-for="item in typeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button type="primary" @click="openForm()"
          ><Icon icon="ep:plus" class="mr-5px" />新增来源</el-button
        >
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="80" />
      <el-table-column label="来源名称" prop="name" min-width="150" />
      <el-table-column label="类型" width="130">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column label="专属码" prop="code" width="150" />
      <el-table-column label="专属入口" min-width="260">
        <template #default="{ row }">
          <span class="text-12px text-gray-500">{{ entryUrl(row.code) }}</span>
          <el-button link type="primary" class="ml-8px" @click="copyEntry(row.code)"
            >复制</el-button
          >
        </template>
      </el-table-column>
      <el-table-column label="说明" prop="description" min-width="180" show-overflow-tooltip />
      <el-table-column label="排序" prop="sort" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">{{
            row.status === 0 ? '启用' : '停用'
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openForm(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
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

  <el-dialog v-model="formVisible" :title="form.id ? '编辑来源' : '新增来源'" width="560px">
    <el-form label-width="90px">
      <el-form-item label="来源名称"
        ><el-input v-model="form.name" placeholder="如：12 月品鉴会"
      /></el-form-item>
      <el-form-item label="来源类型">
        <el-select v-model="form.type" class="!w-full">
          <el-option
            v-for="item in typeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="专属码">
        <el-input v-model="form.code" placeholder="留空自动生成，如 tasting-1212" />
      </el-form-item>
      <el-form-item label="说明"
        ><el-input v-model="form.description" type="textarea" :rows="2"
      /></el-form-item>
      <el-form-item label="排序"
        ><el-input-number v-model="form.sort" :min="0" class="!w-160px"
      /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import * as SourceApi from '@/api/member/source'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'MemberSource' })

const typeOptions = [
  { value: 1, label: '个人微信分享' },
  { value: 2, label: '线下活动' },
  { value: 3, label: '企微老客' },
  { value: 4, label: '礼赠收礼' },
  { value: 5, label: '团长/合作渠道' },
  { value: 6, label: '自然流量' },
  { value: 7, label: '其他' }
]
const typeText = (type: number) => typeOptions.find((item) => item.value === type)?.label || '-'

const loading = ref(false)
const list = ref<SourceApi.SourceVO[]>([])
const total = ref(0)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: '',
  type: undefined as number | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await SourceApi.getSourcePage(queryParams)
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

const H5_BASE = 'http://47.120.1.217:18094'
const entryUrl = (code?: string) => (code ? H5_BASE + '/pages/public/source?code=' + code : '')
const copyEntry = (code?: string) => {
  if (!code) return
  navigator.clipboard?.writeText(entryUrl(code))
  ElMessage.success('专属入口已复制')
}

const submitting = ref(false)
const formVisible = ref(false)
const form = reactive<any>({})
const openForm = (row?: SourceApi.SourceVO) => {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, row ? { ...row } : { type: 2, sort: 0, status: 0, code: '' })
  formVisible.value = true
}
const submitForm = async () => {
  if (!form.name) {
    ElMessage.warning('请填写来源名称')
    return
  }
  submitting.value = true
  try {
    if (form.id) {
      await SourceApi.updateSource(form)
    } else {
      await SourceApi.createSource(form)
    }
    ElMessage.success('保存成功')
    formVisible.value = false
    await getList()
  } finally {
    submitting.value = false
  }
}
const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除该来源？', '提示', { type: 'warning' })
  await SourceApi.deleteSource(id)
  ElMessage.success('删除成功')
  await getList()
}

onMounted(() => {
  getList()
})
</script>
