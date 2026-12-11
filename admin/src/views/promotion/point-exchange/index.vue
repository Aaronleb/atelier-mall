<template>
  <ContentWrap>
    <el-button type="primary" class="mb-12px" @click="openRule()">新增兑券规则</el-button>
    <el-table v-loading="loading" :data="rules">
      <el-table-column label="编号" prop="id" width="80" />
      <el-table-column label="券名称" prop="couponName" min-width="180" />
      <el-table-column label="券模板ID" prop="couponTemplateId" width="110" />
      <el-table-column label="所需积分" prop="pointCost" width="110" />
      <el-table-column label="每人限兑" prop="perUserLimit" width="110" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">{{
            row.status === 0 ? '启用' : '停用'
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="openRule(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </ContentWrap>

  <ContentWrap>
    <div class="font-bold mb-12px">兑换记录</div>
    <el-table v-loading="recordLoading" :data="records">
      <el-table-column label="会员编号" prop="userId" width="100" />
      <el-table-column label="规则编号" prop="ruleId" width="100" />
      <el-table-column label="券ID" prop="couponId" width="100" />
      <el-table-column label="消耗积分" prop="pointCost" width="110" />
      <el-table-column label="兑换时间" prop="createTime" :formatter="dateFormatter" width="180" />
    </el-table>
    <Pagination
      :total="recordTotal"
      v-model:page="recordParams.pageNo"
      v-model:limit="recordParams.pageSize"
      @pagination="getRecords"
    />
  </ContentWrap>

  <el-dialog v-model="visible" :title="form.id ? '编辑兑券规则' : '新增兑券规则'" width="520px">
    <el-form label-width="100px">
      <el-form-item label="券模板ID"
        ><el-input-number v-model="form.couponTemplateId" :min="1"
      /></el-form-item>
      <el-form-item label="券名称"><el-input v-model="form.couponName" /></el-form-item>
      <el-form-item label="所需积分"
        ><el-input-number v-model="form.pointCost" :min="1"
      /></el-form-item>
      <el-form-item label="每人限兑"
        ><el-input-number v-model="form.perUserLimit" :min="1"
      /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import request from '@/config/axios'
import { dateFormatter } from '@/utils/formatTime'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'PointExchange' })

const loading = ref(false)
const rules = ref<any[]>([])
const getRules = async () => {
  loading.value = true
  try {
    rules.value = (await request.get({ url: '/promotion/point-exchange/rule/list' })) || []
  } finally {
    loading.value = false
  }
}
const visible = ref(false)
const form = reactive<any>({})
const openRule = (row?: any) => {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(
    form,
    row ? { ...row } : { couponTemplateId: 3, pointCost: 100, perUserLimit: 1, status: 0 }
  )
  visible.value = true
}
const submit = async () => {
  if (form.id) {
    await request.put({ url: '/promotion/point-exchange/rule/update', data: form })
  } else {
    await request.post({ url: '/promotion/point-exchange/rule/create', data: form })
  }
  ElMessage.success('保存成功')
  visible.value = false
  await getRules()
}
const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除该规则？', '提示', { type: 'warning' })
  await request.delete({ url: '/promotion/point-exchange/rule/delete', params: { id } })
  ElMessage.success('删除成功')
  await getRules()
}

const recordLoading = ref(false)
const records = ref<any[]>([])
const recordTotal = ref(0)
const recordParams = reactive({ pageNo: 1, pageSize: 10 })
const getRecords = async () => {
  recordLoading.value = true
  try {
    const data = await request.get({
      url: '/promotion/point-exchange/record/page',
      params: recordParams
    })
    records.value = data.list || []
    recordTotal.value = data.total || 0
  } finally {
    recordLoading.value = false
  }
}

onMounted(async () => {
  await getRules()
  await getRecords()
})
</script>
