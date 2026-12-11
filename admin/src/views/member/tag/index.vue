<template>
  <doc-alert title="会员用户、标签、分组" url="https://doc.iocoder.cn/member/user/" />

  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="标签名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入标签名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button type="primary" @click="openForm('create')" v-hasPermi="['member:tag:create']">
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button @click="openGroupDialog" v-hasPermi="['member:tag:update']">
          <Icon icon="ep:folder" class="mr-5px" /> 标签组
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="center" prop="id" width="150px" />
      <el-table-column label="标签名称" align="center" prop="name" />
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        :formatter="dateFormatter"
        width="180px"
      />
      <el-table-column label="操作" align="center" width="150px">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
            v-hasPermi="['member:tag:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['member:tag:delete']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 标签组管理 -->
  <el-dialog v-model="groupVisible" title="标签组管理" width="560px">
    <div class="flex items-center mb-12px">
      <el-input v-model="newGroupName" placeholder="标签组名称，如：画像标签" class="!w-300px" />
      <el-button type="primary" class="ml-8px" @click="createGroup">新增</el-button>
    </div>
    <el-table :data="groups" size="small">
      <el-table-column label="编号" prop="id" width="80" />
      <el-table-column label="名称" prop="name" />
      <el-table-column label="来源类型" width="140">
        <template #default="{ row }">{{ sourceTypeText(row.sourceType) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90">
        <template #default="{ row }">
          <el-button link type="danger" @click="deleteGroup(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-dialog>

  <!-- 表单弹窗：添加/修改 -->
  <TagForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts" name="MemberTag">
import { dateFormatter } from '@/utils/formatTime'
import * as TagApi from '@/api/member/tag'
import TagForm from './TagForm.vue'
const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: null,
  createTime: []
})
const queryFormRef = ref() // 搜索的表单

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await TagApi.getMemberTagPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await TagApi.deleteMemberTag(id)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

// ========== 标签组管理 ==========
const groupVisible = ref(false)
const groups = ref<any[]>([])
const newGroupName = ref('')

const sourceTypeText = (type: number) =>
  (({ 1: '自报', 2: '人工', 3: '订单行为', 4: '获客' }) as any)[type] || '-'

const loadGroups = async () => {
  groups.value = (await TagApi.getTagGroupList()) || []
}
const openGroupDialog = async () => {
  await loadGroups()
  groupVisible.value = true
}
const createGroup = async () => {
  if (!newGroupName.value.trim()) {
    message.warning('请填写标签组名称')
    return
  }
  await TagApi.createTagGroup({
    name: newGroupName.value.trim(),
    sourceType: 2,
    sort: 0,
    status: 0
  })
  message.success('创建成功')
  newGroupName.value = ''
  await loadGroups()
}
const deleteGroup = async (id: number) => {
  try {
    await message.delConfirm()
    await TagApi.deleteTagGroup(id)
    message.success(t('common.delSuccess'))
    await loadGroups()
  } catch {}
}

/** 初始化 **/
onMounted(() => {
  getList()
  loadGroups()
})
</script>
