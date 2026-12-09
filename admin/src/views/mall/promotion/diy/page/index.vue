<template>
  <doc-alert title="【营销】商城装修" url="https://doc.iocoder.cn/mall/diy/" />

  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="页面名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入页面名称"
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
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['promotion:diy-page:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="center" prop="id" width="80px" />
      <el-table-column label="预览图" align="center" prop="previewPicUrls" width="120px">
        <template #default="scope">
          <el-image
            class="h-40px max-w-40px"
            v-for="(url, index) in scope.row.previewPicUrls"
            :key="index"
            :src="url"
            :preview-src-list="scope.row.previewPicUrls"
            :initial-index="Number(index)"
            preview-teleported
          />
        </template>
      </el-table-column>
      <el-table-column label="页面名称" align="center" prop="name" />
      <el-table-column label="发布状态" align="center" width="150px">
        <template #default="scope">
          <el-tag type="success" class="mr-6px">v{{ scope.row.publishedVersion ?? 0 }}</el-tag>
          <el-tag v-if="scope.row.hasUnpublishedDraft" type="warning">有未发布草稿</el-tag>
          <el-tag v-else type="info">已同步</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column
        label="最近发布时间"
        align="center"
        prop="lastPublishTime"
        :formatter="dateFormatter"
        width="170px"
      />
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        :formatter="dateFormatter"
        width="170px"
      />
      <el-table-column label="操作" align="center" width="260px">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="handleDecorate(scope.row.id)"
            v-hasPermi="['promotion:diy-page:update']"
          >
            装修
          </el-button>
          <el-button
            link
            type="success"
            @click="handlePublish(scope.row)"
            v-hasPermi="['promotion:diy-page:publish']"
          >
            发布
          </el-button>
          <el-button
            link
            type="info"
            @click="openPublishLog(scope.row)"
            v-hasPermi="['promotion:diy-page:query']"
          >
            发布记录
          </el-button>
          <el-button
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
            v-hasPermi="['promotion:diy-page:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['promotion:diy-page:delete']"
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

  <!-- 表单弹窗：添加/修改 -->
  <DiyPageForm ref="formRef" @success="getList" />
  <!-- 发布审计记录弹窗（FR-004） -->
  <DiyPublishLogDialog ref="publishLogRef" />
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as DiyPageApi from '@/api/mall/promotion/diy/page'
import DiyPageForm from './DiyPageForm.vue'
import DiyPublishLogDialog from './DiyPublishLogDialog.vue'

/** 装修页面 */
defineOptions({ name: 'DiyPage' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref<DiyPageApi.DiyPageVO[]>([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: null,
  createTime: [] as string[]
})
const queryFormRef = ref() // 搜索的表单

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await DiyPageApi.getDiyPagePage(queryParams)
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

/** 发布草稿上线（FR-004：独立权限 + 二次确认 + 失败保护） */
const handlePublish = async (row: DiyPageApi.DiyPageVO) => {
  if (!row.id) return
  try {
    await message.confirm(
      `确认发布页面「${row.name}」的当前草稿至线上？发布前将自动校验引用的商品与页面路径；若校验失败将保留线上原版本。`
    )
    const res = await DiyPageApi.publishDiyPage({ id: row.id })
    message.success(`发布成功，当前线上版本 v${res?.publishedVersion ?? ''}`)
    await getList()
  } catch {
    // 取消确认或接口校验失败由全局拦截器提示具体原因
  }
}

/** 查看发布审计记录 */
const publishLogRef = ref()
const openPublishLog = (row: DiyPageApi.DiyPageVO) => {
  if (!row.id) return
  publishLogRef.value.open(row.id, row.name)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await DiyPageApi.deleteDiyPage(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 打开装修页面 */
const { push } = useRouter()
const handleDecorate = (id: number) => {
  push({ name: 'DiyPageDecorate', params: { id } })
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
