<template>
  <ContentWrap>
    <el-form :model="config" label-width="110px" class="max-w-720px">
      <el-form-item label="启用企微同步">
        <el-switch v-model="config.enabled" />
      </el-form-item>
      <el-form-item label="CorpId">
        <el-input v-model="config.corpid" placeholder="企业微信 CorpId" />
      </el-form-item>
      <el-form-item label="AgentId">
        <el-input v-model="config.agentId" placeholder="应用 AgentId" />
      </el-form-item>
      <el-form-item label="Secret">
        <el-input
          v-model="config.secret"
          type="password"
          show-password
          :placeholder="config.secretConfigured ? '已配置，留空表示不修改' : '应用 Secret'"
        />
      </el-form-item>
      <el-form-item label="自动同步标签">
        <el-switch v-model="config.syncTags" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveConfig">保存配置</el-button>
        <el-alert
          class="!w-420px ml-12px"
          type="warning"
          :closable="false"
          show-icon
          title="真实标签同步需甲方提供企微凭据并开通外部联系人权限，未配置时同步会记录失败日志，可在下方重试"
        />
      </el-form-item>
    </el-form>
  </ContentWrap>

  <el-tabs v-model="activeTab">
    <el-tab-pane label="会员绑定" name="contact">
      <ContentWrap>
        <el-button type="primary" class="mb-12px" @click="openBind()">绑定会员与企微</el-button>
        <el-table v-loading="loading" :data="list">
          <el-table-column label="会员编号" prop="userId" width="100" />
          <el-table-column label="外部联系人ID" prop="externalUserid" min-width="200" />
          <el-table-column label="员工ID" prop="followUserId" width="140" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag
                :type="row.status === 2 ? 'success' : row.status === 3 ? 'danger' : 'warning'"
              >
                {{ row.status === 2 ? '已关联' : row.status === 3 ? '同步失败' : '待核对' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            label="最近同步"
            prop="lastSyncTime"
            :formatter="dateFormatter"
            width="180"
          />
          <el-table-column label="操作" width="220">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleSync(row)">同步标签</el-button>
              <el-button link type="primary" @click="openBind(row)">编辑</el-button>
              <el-button link type="danger" @click="handleUnbind(row)">解绑</el-button>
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
    <el-tab-pane label="同步日志" name="log" lazy>
      <ContentWrap>
        <el-table v-loading="logLoading" :data="logs">
          <el-table-column label="会员编号" prop="userId" width="100" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">{{ row.type === 1 ? '标签同步' : '身份关联' }}</template>
          </el-table-column>
          <el-table-column label="结果" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 0 ? 'success' : 'danger'">{{
                row.status === 0 ? '成功' : '失败'
              }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="内容" prop="detail" min-width="320" />
          <el-table-column label="时间" prop="createTime" :formatter="dateFormatter" width="180" />
        </el-table>
        <Pagination
          :total="logTotal"
          v-model:page="logParams.pageNo"
          v-model:limit="logParams.pageSize"
          @pagination="getLogs"
        />
      </ContentWrap>
    </el-tab-pane>
  </el-tabs>

  <el-dialog v-model="bindVisible" title="绑定会员与企微联系人" width="480px">
    <el-form label-width="100px">
      <el-form-item label="会员编号"
        ><el-input-number v-model="bindForm.userId" :min="1"
      /></el-form-item>
      <el-form-item label="外部联系人"><el-input v-model="bindForm.externalUserid" /></el-form-item>
      <el-form-item label="员工ID"><el-input v-model="bindForm.followUserId" /></el-form-item>
      <el-form-item label="备注"><el-input v-model="bindForm.remark" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="bindVisible = false">取消</el-button>
      <el-button type="primary" @click="submitBind">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import * as Api from '@/api/member/wecom'
import { dateFormatter } from '@/utils/formatTime'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'MemberWecom' })

const activeTab = ref('contact')
const config = reactive<any>({
  enabled: false,
  corpid: '',
  agentId: '',
  secret: '',
  syncTags: true
})
const saveConfig = async () => {
  await Api.saveWecomConfig(config)
  ElMessage.success('配置已保存')
  config.secret = ''
  await loadConfig()
}
const loadConfig = async () => {
  const data = await Api.getWecomConfig()
  Object.assign(config, data || {})
}

const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const queryParams = reactive({ pageNo: 1, pageSize: 10 })
const getList = async () => {
  loading.value = true
  try {
    const data = await Api.getContactPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const bindVisible = ref(false)
const bindForm = reactive<any>({})
const openBind = (row?: any) => {
  Object.keys(bindForm).forEach((key) => delete bindForm[key])
  Object.assign(bindForm, row ? { ...row } : { userId: 1 })
  bindVisible.value = true
}
const submitBind = async () => {
  await Api.bindContact(bindForm)
  ElMessage.success('绑定成功')
  bindVisible.value = false
  await getList()
}
const handleUnbind = async (row: any) => {
  await ElMessageBox.confirm('确认解除绑定？', '提示', { type: 'warning' })
  await Api.unbindContact(row.userId)
  ElMessage.success('已解绑')
  await getList()
}
const handleSync = async (row: any) => {
  const detail = await Api.syncTags({ userId: row.userId, tagIds: [] })
  ElMessage.success(detail || '已提交同步')
  await getList()
  await getLogs()
}

const logLoading = ref(false)
const logs = ref<any[]>([])
const logTotal = ref(0)
const logParams = reactive({ pageNo: 1, pageSize: 10 })
const getLogs = async () => {
  logLoading.value = true
  try {
    const data = await Api.getSyncLogPage(logParams)
    logs.value = data.list || []
    logTotal.value = data.total || 0
  } finally {
    logLoading.value = false
  }
}

onMounted(async () => {
  await loadConfig()
  await getList()
  await getLogs()
})
</script>
