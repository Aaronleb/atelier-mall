<template>
  <ContentWrap>
    <el-form :inline="true" :model="queryParams" label-width="90px">
      <el-form-item label="来源">
        <el-select v-model="queryParams.sourceId" class="!w-180px" clearable placeholder="全部来源">
          <el-option v-for="item in sources" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="包含标签">
        <el-select
          v-model="queryParams.tagIds"
          class="!w-320px"
          multiple
          clearable
          placeholder="选择标签"
        >
          <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="匹配方式">
        <el-radio-group v-model="queryParams.tagMatchType">
          <el-radio :value="1">任一（同组或）</el-radio>
          <el-radio :value="2">全部（跨组且）</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="排除标签">
        <el-select
          v-model="queryParams.excludeTagIds"
          class="!w-260px"
          multiple
          clearable
          placeholder="选择要排除的标签"
        >
          <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery"
          ><Icon icon="ep:search" class="mr-5px" />筛选</el-button
        >
        <el-button :loading="exporting" @click="handleExport"
          ><Icon icon="ep:download" class="mr-5px" />导出</el-button
        >
      </el-form-item>
    </el-form>
    <div class="text-14px text-gray-600"
      >共筛选出 <span class="text-16px font-bold">{{ total }}</span> 位客户</div
    >
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="会员编号" prop="id" width="100" />
      <el-table-column label="昵称" prop="nickname" min-width="120" />
      <el-table-column label="手机号" prop="mobile" width="140" />
      <el-table-column label="来源" prop="sourceName" width="140" />
      <el-table-column label="标签" min-width="220">
        <template #default="{ row }">
          <el-tag v-for="name in row.tagNames" :key="name" size="small" class="mr-6px mb-6px">{{
            name
          }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" prop="createTime" :formatter="dateFormatter" width="180" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openArchive(row.id)">查看档案</el-button>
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
</template>

<script setup lang="ts">
import * as ArchiveApi from '@/api/member/archive'
import * as TagApi from '@/api/member/tag'
import * as SourceApi from '@/api/member/source'
import download from '@/utils/download'
import { dateFormatter } from '@/utils/formatTime'

defineOptions({ name: 'MemberFilter' })

const loading = ref(false)
const exporting = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const sources = ref<any[]>([])
const tags = ref<any[]>([])

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  sourceId: undefined as number | undefined,
  tagIds: [] as number[],
  excludeTagIds: [] as number[],
  tagMatchType: 1
})

const buildQuery = () => ({
  ...queryParams,
  tagIds: queryParams.tagIds.length ? queryParams.tagIds : undefined,
  excludeTagIds: queryParams.excludeTagIds.length ? queryParams.excludeTagIds : undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await ArchiveApi.filterMembers(buildQuery())
    list.value = data.list || []
    total.value = Number(data.total || 0)
  } finally {
    loading.value = false
  }
}
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const handleExport = async () => {
  exporting.value = true
  try {
    const params: any = buildQuery()
    delete params.pageNo
    delete params.pageSize
    const data = await ArchiveApi.exportMembers(params)
    download.excel(data, '会员筛选结果.xlsx')
  } finally {
    exporting.value = false
  }
}

const openArchive = (userId: number) => {
  window.open('/member/user/detail/' + userId, '_blank')
}

const loadMeta = async () => {
  sources.value = (await SourceApi.getSourceList()) || []
  tags.value = (await TagApi.getSimpleTagList()) || []
}

onMounted(async () => {
  await loadMeta()
  await getList()
})
</script>
