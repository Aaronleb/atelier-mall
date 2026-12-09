<template>
  <Dialog v-model="dialogVisible" title="人工调整会员积分（审计留痕）" width="520px">
    <el-alert
      type="warning"
      :closable="false"
      show-icon
      class="mb-16px"
      title="人工调整仅新增流水并记入审计日志，严禁修改历史流水；扣减不得超过会员当前可用积分。"
    />
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="会员编号" prop="userId">
        <el-input-number
          v-model="formData.userId"
          :min="1"
          :precision="0"
          controls-position="right"
          class="!w-full"
          placeholder="请输入会员 ID"
        />
      </el-form-item>
      <el-form-item label="调整方向" prop="direction">
        <el-radio-group v-model="formData.direction">
          <el-radio-button value="ADD">增加积分 (+)</el-radio-button>
          <el-radio-button value="DEDUCT">扣减积分 (-)</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="变动数量" prop="amount">
        <el-input-number
          v-model="formData.amount"
          :min="1"
          :max="1000000"
          :precision="0"
          controls-position="right"
          class="!w-full"
        />
      </el-form-item>
      <el-form-item label="调整原因" prop="reason">
        <el-input
          v-model="formData.reason"
          type="textarea"
          :rows="3"
          maxlength="300"
          show-word-limit
          placeholder="必填：请明确说明调整背景（如客诉补偿、活动补发、误发扣回）"
        />
      </el-form-item>
      <el-form-item label="凭证说明" prop="voucherDesc">
        <el-input
          v-model="formData.voucherDesc"
          maxlength="200"
          placeholder="选填：工单号 / 审批单号 / 凭证说明"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        确认提交
      </el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import * as PointV2Api from '@/api/member/point/v2'

defineOptions({ name: 'ManualAdjustDialog' })

const emit = defineEmits<{ (e: 'success'): void }>()

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive({
  userId: undefined as number | undefined,
  direction: 'ADD' as 'ADD' | 'DEDUCT',
  amount: 10,
  reason: '',
  voucherDesc: ''
})

const formRules: FormRules = {
  userId: [{ required: true, message: '请输入会员编号', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入变动数量', trigger: 'blur' }],
  reason: [
    { required: true, message: '调整原因为必填项', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (!value || !String(value).trim()) {
          callback(new Error('调整原因不能为空白'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const open = (userId?: number) => {
  formData.userId = userId
  formData.direction = 'ADD'
  formData.amount = 10
  formData.reason = ''
  formData.voucherDesc = ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid || !formData.userId) return

  const signedPoint = formData.direction === 'ADD' ? formData.amount : -formData.amount
  const actionLabel = signedPoint > 0 ? `增加 ${formData.amount} 积分` : `扣减 ${formData.amount} 积分`

  try {
    await ElMessageBox.confirm(
      `确认为会员 #${formData.userId} ${actionLabel}？\n原因：${formData.reason.trim()}`,
      '人工调整积分 · 二次确认',
      {
        confirmButtonText: '确认执行',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  submitting.value = true
  try {
    await PointV2Api.manualAdjustPoint({
      userId: formData.userId,
      adjustPoint: signedPoint,
      reason: formData.reason.trim(),
      voucherDesc: formData.voucherDesc.trim()
    })
    ElMessage.success('人工调整积分成功，已记入审计日志')
    dialogVisible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>
