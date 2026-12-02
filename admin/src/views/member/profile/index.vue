<template>
  <ContentWrap>
    <el-form :inline="true" class="-mb-15px">
      <el-form-item>
        <el-button type="primary" @click="openForm()"><Icon icon="ep:plus" class="mr-5px" />新增题目</el-button>
        <el-button @click="getList"><Icon icon="ep:refresh" class="mr-5px" />刷新</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="排序" prop="sort" width="80" />
      <el-table-column label="题目" prop="title" min-width="180" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ row.type === 2 ? '多选' : '单选' }}</template>
      </el-table-column>
      <el-table-column label="阶段" width="90">
        <template #default="{ row }">{{ row.stage === 1 ? '核心' : '更多' }}</template>
      </el-table-column>
      <el-table-column label="选项" min-width="320">
        <template #default="{ row }">
          <el-tag v-for="option in row.options" :key="option.id" class="mr-6px mb-6px" size="small">
            {{ option.label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">{{ row.status === 0 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openForm(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </ContentWrap>

  <el-dialog v-model="formVisible" :title="form.id ? '编辑题目' : '新增题目'" width="600px">
    <el-form label-width="90px">
      <el-form-item label="题目"><el-input v-model="form.title" placeholder="如：消费用途" /></el-form-item>
      <el-form-item label="类型">
        <el-radio-group v-model="form.type">
          <el-radio :value="1">单选</el-radio>
          <el-radio :value="2">多选</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="阶段">
        <el-radio-group v-model="form.stage">
          <el-radio :value="1">核心（先问）</el-radio>
          <el-radio :value="2">更多（可跳过）</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" class="!w-160px" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="选项">
        <div class="w-full">
          <div v-for="(option, index) in form.options" :key="index" class="flex items-center mb-8px">
            <el-input v-model="option.label" placeholder="选项文案" class="!w-320px" />
            <el-button type="danger" link class="ml-8px" @click="form.options.splice(index, 1)">删除</el-button>
          </div>
          <el-button size="small" @click="form.options.push({ label: '', sort: form.options.length + 1, status: 0 })">
            + 添加选项
          </el-button>
          <div class="text-12px text-gray-500 mt-8px">保存时会按选项文案自动创建/复用画像标签</div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
  import * as ProfileApi from '@/api/member/profile'
  import { ElMessage, ElMessageBox } from 'element-plus'

  defineOptions({ name: 'MemberProfile' })

  const loading = ref(false)
  const list = ref<ProfileApi.ProfileQuestionVO[]>([])
  const getList = async () => {
    loading.value = true
    try {
      list.value = (await ProfileApi.getQuestionList()) || []
    } finally {
      loading.value = false
    }
  }

  const submitting = ref(false)
  const formVisible = ref(false)
  const form = reactive<any>({})
  const openForm = (row?: ProfileApi.ProfileQuestionVO) => {
    Object.keys(form).forEach((key) => delete form[key])
    Object.assign(form, row
      ? { ...row, options: (row.options || []).map((o) => ({ ...o })) }
      : { type: 2, stage: 2, sort: 0, status: 0, options: [{ label: '', sort: 1, status: 0 }] })
    formVisible.value = true
  }
  const submitForm = async () => {
    if (!form.title) {
      ElMessage.warning('请填写题目')
      return
    }
    const options = (form.options || []).filter((o: any) => o.label)
    if (!options.length) {
      ElMessage.warning('请至少配置一个选项')
      return
    }
    submitting.value = true
    try {
      const payload = { ...form, options }
      if (form.id) {
        await ProfileApi.updateQuestion(payload)
      } else {
        await ProfileApi.createQuestion(payload)
      }
      ElMessage.success('保存成功')
      formVisible.value = false
      await getList()
    } finally {
      submitting.value = false
    }
  }
  const handleDelete = async (id: number) => {
    await ElMessageBox.confirm('确认删除该题目？已有答案将保留历史记录', '提示', { type: 'warning' })
    await ProfileApi.deleteQuestion(id)
    ElMessage.success('删除成功')
    await getList()
  }

  onMounted(() => {
    getList()
  })
</script>
