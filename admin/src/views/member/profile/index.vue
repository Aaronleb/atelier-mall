<template>
  <ContentWrap>
    <el-alert
      title="会员原始资料字段配置（V2 FR-030 / FR-031）：本页仅维护商城原始资料字段与第三方同步开关，不在商城内另建独立标签规则或分群平台。已有会员答案的字段禁止物理删除或破坏性变更，请使用停用。"
      type="info"
      :closable="false"
      class="mb-15px"
    />
    <el-form :inline="true" class="-mb-15px">
      <el-form-item>
        <el-button type="primary" @click="openForm()"
          ><Icon icon="ep:plus" class="mr-5px" />新增资料字段</el-button
        >
        <el-button @click="getList"><Icon icon="ep:refresh" class="mr-5px" />刷新</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="排序" prop="sort" width="70" />
      <el-table-column label="字段/题目名称" prop="title" min-width="150" />
      <el-table-column label="用途说明" prop="purpose" min-width="180" show-overflow-tooltip />
      <el-table-column label="采集入口" prop="collectEntry" width="120" />
      <el-table-column label="类型" width="80">
        <template #default="{ row }">{{ row.type === 2 ? '多选' : '单选' }}</template>
      </el-table-column>
      <el-table-column label="必填" width="70">
        <template #default="{ row }">
          <el-tag :type="row.required ? 'danger' : 'info'" size="small">{{
            row.required ? '是' : '否'
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="第三方同步" width="140">
        <template #default="{ row }">
          <el-tag :type="row.allowThirdPartySync ? 'success' : 'info'" size="small">
            {{ row.allowThirdPartySync ? '允许' : '不同步' }}
          </el-tag>
          <div v-if="row.allowThirdPartySync" class="text-12px text-gray-500 mt-2px">
            {{ row.thirdPartyFieldKey || '映射待完善' }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="已填人数" prop="answerCount" width="85" />
      <el-table-column label="选项" min-width="220">
        <template #default="{ row }">
          <el-tag v-for="option in row.options" :key="option.id" class="mr-6px mb-6px" size="small">
            {{ option.label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'info'">{{
            row.status === 0 ? '启用' : '停用'
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openForm(row)">编辑</el-button>
          <el-button
            type="danger"
            link
            :disabled="(row.answerCount || 0) > 0"
            @click="handleDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </ContentWrap>

  <el-dialog v-model="formVisible" :title="form.id ? '编辑资料字段' : '新增资料字段'" width="640px">
    <el-form label-width="115px">
      <el-form-item label="字段名称"
        ><el-input v-model="form.title" placeholder="如：口味偏好"
      /></el-form-item>
      <el-form-item label="用途说明">
        <el-input
          v-model="form.purpose"
          type="textarea"
          :rows="2"
          placeholder="向会员说明填写目的与使用范围"
        />
      </el-form-item>
      <el-form-item label="采集入口">
        <el-select v-model="form.collectEntry" class="!w-220px">
          <el-option label="个人中心资料页 (PROFILE_PAGE)" value="PROFILE_PAGE" />
          <el-option label="注册后可选引导 (POST_REGISTER)" value="POST_REGISTER" />
          <el-option label="购买后引导 (POST_ORDER)" value="POST_ORDER" />
          <el-option label="全部入口 (ALL)" value="ALL" />
        </el-select>
      </el-form-item>
      <el-form-item label="类型">
        <el-radio-group v-model="form.type" :disabled="(form.answerCount || 0) > 0">
          <el-radio :value="1">单选</el-radio>
          <el-radio :value="2">多选</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="是否必填">
        <el-switch v-model="form.required" />
        <span class="text-12px text-gray-500 ml-8px">非必要资料请保持关闭（允许用户跳过）</span>
      </el-form-item>
      <el-form-item label="允许同步第三方">
        <el-switch v-model="form.allowThirdPartySync" />
      </el-form-item>
      <el-form-item v-if="form.allowThirdPartySync" label="第三方映射键">
        <el-input
          v-model="form.thirdPartyFieldKey"
          placeholder="如：taste_preference（未配置将标记映射待完善）"
        />
      </el-form-item>
      <el-form-item label="排序"
        ><el-input-number v-model="form.sort" :min="0" class="!w-160px"
      /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">启用</el-radio>
          <el-radio :value="1">停用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="选项">
        <div class="w-full">
          <div
            v-for="(option, index) in form.options"
            :key="index"
            class="flex items-center mb-8px"
          >
            <el-input v-model="option.label" placeholder="选项文案" class="!w-320px" />
            <el-button
              v-if="!option.id || (form.answerCount || 0) === 0"
              type="danger"
              link
              class="ml-8px"
              @click="form.options.splice(index, 1)"
            >
              删除
            </el-button>
          </div>
          <el-button
            size="small"
            @click="form.options.push({ label: '', sort: form.options.length + 1, status: 0 })"
          >
            + 添加选项
          </el-button>
          <div class="text-12px text-gray-500 mt-8px">
            已有会员答案的字段不支持移除历史选项或修改题型，请通过停用原字段并新增字段完成演进。
          </div>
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
  Object.assign(
    form,
    row
      ? { ...row, options: (row.options || []).map((o) => ({ ...o })) }
      : {
          type: 2,
          stage: 2,
          purpose: '',
          collectEntry: 'PROFILE_PAGE',
          required: false,
          allowThirdPartySync: false,
          thirdPartyFieldKey: '',
          sort: 0,
          status: 0,
          answerCount: 0,
          options: [{ label: '', sort: 1, status: 0 }]
        }
  )
  formVisible.value = true
}
const submitForm = async () => {
  if (!form.title) {
    ElMessage.warning('请填写字段名称')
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
const handleDelete = async (row: ProfileApi.ProfileQuestionVO) => {
  if ((row.answerCount || 0) > 0) {
    ElMessage.warning('该字段已有会员答案，不可物理删除，请点击编辑将其设为停用')
    return
  }
  await ElMessageBox.confirm('确认删除该资料字段？', '提示', { type: 'warning' })
  await ProfileApi.deleteQuestion(row.id!)
  ElMessage.success('删除成功')
  await getList()
}

onMounted(() => {
  getList()
})
</script>
