<template>
  <ContentWrap>
    <el-alert
      type="warning"
      :closable="false"
      show-icon
      title="规则未冻结（frozen=0）时，积分抵扣、推荐奖励、礼赠积分、团长佣金会按安全策略拦截或待确认；请取得甲方书面确认后再冻结。"
      class="mb-16px"
    />
    <el-form :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="模块">
        <el-select v-model="queryParams.moduleName" class="!w-180px" clearable placeholder="全部模块">
          <el-option v-for="item in moduleOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" />查询
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" />重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="OQ" prop="oqCode" width="100" />
      <el-table-column label="模块" prop="moduleName" width="110" />
      <el-table-column label="规则名称" prop="ruleName" min-width="180" />
      <el-table-column label="规则键" prop="ruleKey" min-width="240" show-overflow-tooltip />
      <el-table-column label="冻结状态" width="110" align="center">
        <template #default="{ row }">
          <el-tag :type="row.frozen ? 'success' : 'warning'">
            {{ row.frozen ? '已冻结' : '待确认' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="版本" prop="version" width="80" align="center" />
      <el-table-column label="前台公开" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.publicVisible ? 'info' : 'info'" effect="plain">
            {{ row.publicVisible ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最近更新" prop="updateTime" width="170" :formatter="dateFormatter" />
      <el-table-column label="说明" prop="remark" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="190" fixed="right">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            v-hasPermi="['member:config:save']"
            @click="openForm(row)"
          >
            编辑
          </el-button>
          <el-button
            link
            :type="row.frozen ? 'warning' : 'success'"
            v-hasPermi="['member:config:save']"
            @click="toggleFrozen(row)"
          >
            {{ row.frozen ? '解除冻结' : '确认冻结' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </ContentWrap>

  <Dialog v-model="formVisible" :title="`编辑规则：${form.ruleKey || ''}`" width="720px">
    <el-form :model="form" label-width="100px">
      <el-form-item label="OQ 编号">
        <el-input v-model="form.oqCode" disabled />
      </el-form-item>
      <el-form-item label="模块">
        <el-input v-model="form.moduleName" disabled />
      </el-form-item>
      <el-form-item label="规则名称">
        <el-input v-model="form.ruleName" disabled />
      </el-form-item>
      <el-form-item label="规则 JSON" required>
        <el-input
          v-model="form.ruleValueJson"
          type="textarea"
          :rows="12"
          spellcheck="false"
          placeholder='请输入合法 JSON，例如 {"pointToCent":10,"maxDeductPercent":50}'
        />
        <div class="mt-8px flex gap-8px">
          <el-button size="small" @click="formatJson">格式化 JSON</el-button>
          <span class="text-12px text-gray-500">保存前会校验 JSON 合法性；版本号由后端自动递增</span>
        </div>
      </el-form-item>
      <el-form-item label="前台公开">
        <el-switch v-model="form.publicVisible" />
        <span class="ml-8px text-12px text-gray-500">开启后允许前台读取用于规则说明展示</span>
      </el-form-item>
      <el-form-item label="变更说明">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="记录本次调整依据/甲方确认信息" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="formVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
  import { dateFormatter } from '@/utils/formatTime'
  import * as RuleConfigApi from '@/api/member/ruleConfig'
  import type { RuleConfigVO } from '@/api/member/ruleConfig'
  import { ElMessage, ElMessageBox } from 'element-plus'

  defineOptions({ name: 'MemberRuleConfig' })

  const moduleOptions = ['source', 'point', 'gift', 'referral', 'captain', 'compliance']

  const loading = ref(false)
  const saving = ref(false)
  const list = ref<RuleConfigVO[]>([])
  const queryParams = reactive<{ moduleName?: string }>({ moduleName: undefined })

  const formVisible = ref(false)
  const form = reactive<RuleConfigVO>({ ruleKey: '' })

  const getList = async () => {
    loading.value = true
    try {
      list.value = (await RuleConfigApi.getRuleConfigList(queryParams)) || []
    } finally {
      loading.value = false
    }
  }

  const handleQuery = () => getList()

  const resetQuery = () => {
    queryParams.moduleName = undefined
    getList()
  }

  const openForm = (row: RuleConfigVO) => {
    Object.keys(form).forEach((key) => delete (form as any)[key])
    Object.assign(form, {
      ...row,
      ruleValueJson: prettyJson(row.ruleValueJson),
    })
    formVisible.value = true
  }

  const prettyJson = (value?: string) => {
    if (!value) return ''
    try {
      return JSON.stringify(JSON.parse(value), null, 2)
    } catch (e) {
      return value
    }
  }

  const formatJson = () => {
    try {
      form.ruleValueJson = JSON.stringify(JSON.parse(form.ruleValueJson || '{}'), null, 2)
    } catch (e) {
      ElMessage.error('JSON 格式不正确，请先修正')
    }
  }

  const submitForm = async () => {
    try {
      JSON.parse(form.ruleValueJson || '{}')
    } catch (e) {
      ElMessage.error('规则 JSON 格式不正确')
      return
    }
    saving.value = true
    try {
      await RuleConfigApi.saveRuleConfig(form)
      ElMessage.success('规则已保存，版本号已递增')
      formVisible.value = false
      await getList()
    } finally {
      saving.value = false
    }
  }

  const toggleFrozen = async (row: RuleConfigVO) => {
    const nextFrozen = !row.frozen
    const action = nextFrozen ? '冻结' : '解除冻结'
    const { value } = await ElMessageBox.prompt(
      `确认${action}规则「${row.ruleName || row.ruleKey}」？请填写依据（将写入备注）。`,
      `${action}规则`,
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        inputPlaceholder: nextFrozen ? '如：甲方 2026-12-09 书面确认' : '如：甲方要求恢复待确认状态',
        inputValidator: (val) => (val && val.trim() ? true : '请填写依据'),
      },
    )
    await RuleConfigApi.updateRuleConfigFrozen({
      ruleKey: row.ruleKey,
      frozen: nextFrozen,
      remark: value,
    })
    ElMessage.success(`已${action}`)
    await getList()
  }

  onMounted(getList)
</script>
