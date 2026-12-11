<template>
  <div v-loading="loading">
    <el-row :gutter="10">
      <!-- 左上角：基本信息 -->
      <el-col :span="14" class="detail-info-item">
        <UserBasicInfo :user="user">
          <template #header>
            <div class="card-header">
              <CardTitle title="基本信息" />
              <el-button size="small" text type="primary" @click="openForm('update')">
                编辑
              </el-button>
            </div>
          </template>
        </UserBasicInfo>
      </el-col>
      <!-- 右上角：账户信息 -->
      <el-col :span="10" class="detail-info-item">
        <el-card class="h-full" shadow="never">
          <template #header>
            <CardTitle title="账户信息" />
          </template>
          <UserAccountInfo :user="user" :wallet="wallet" />
        </el-card>
      </el-col>
      <!-- 下边：账户明细 -->
      <!-- TODO 芋艿：【订单管理】【售后管理】【收藏记录】-->
      <el-card header="账户明细" shadow="never" style="width: 100%; margin-top: 20px">
        <template #header>
          <CardTitle title="账户明细" />
        </template>
        <el-tabs>
          <el-tab-pane label="积分">
            <UserPointList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="签到" lazy>
            <UserSignList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="成长值" lazy>
            <UserExperienceRecordList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="余额" lazy>
            <UserBalanceList v-if="wallet.id" :wallet-id="wallet.id" />
          </el-tab-pane>
          <el-tab-pane label="收货地址" lazy>
            <UserAddressList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="订单管理" lazy>
            <UserOrderList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="售后管理" lazy>
            <UserAfterSaleList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="收藏记录" lazy>
            <UserFavoriteList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="优惠劵" lazy>
            <UserCouponList :user-id="id" />
          </el-tab-pane>
          <el-tab-pane label="推广用户" lazy>
            <UserBrokerageList :bind-user-id="id" />
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </el-row>
  </div>

  <!-- 会员档案（PRD B04） -->
  <el-card class="w-full mt-20px" shadow="never">
    <template #header>
      <div class="card-header">
        <CardTitle title="会员档案" />
        <div>
          <el-button size="small" type="primary" @click="openTagDialog">人工打标</el-button>
          <el-button
            size="small"
            type="success"
            v-hasPermi="['member:profile:update']"
            @click="openProfileDialog"
          >
            编辑画像
          </el-button>
        </div>
      </div>
    </template>
    <el-descriptions :column="3" border>
      <el-descriptions-item label="首次来源">{{
        archive.sourceName || '未记录'
      }}</el-descriptions-item>
      <el-descriptions-item label="注册时间">{{
        formatDate(archive.createTime)
      }}</el-descriptions-item>
      <el-descriptions-item label="当前积分">{{ archive.point ?? 0 }}</el-descriptions-item>
    </el-descriptions>
    <div class="mt-12px">
      <div class="font-bold mb-8px">标签（画像=绿色，人工=黄色）</div>
      <el-tag
        v-for="tag in archive.tags"
        :key="tag.id"
        class="mr-6px mb-6px"
        :type="tag.sourceType === 2 ? 'warning' : 'success'"
        closable
        @close="removeTag(tag.id)"
      >
        {{ tag.name }}
      </el-tag>
      <span v-if="!archive.tags || archive.tags.length === 0" class="text-gray-500">暂无标签</span>
    </div>
    <div class="mt-12px">
      <div class="font-bold mb-8px">画像答案</div>
      <div v-for="(answer, index) in archive.answers" :key="index" class="mb-4px text-13px">
        {{ answer.question }}：{{ (answer.options || []).join('、') }}
      </div>
      <span v-if="!archive.answers || archive.answers.length === 0" class="text-gray-500"
        >未填写</span
      >
    </div>
    <div class="mt-12px">
      <div class="font-bold mb-8px">跟进记录</div>
      <div class="flex mb-8px">
        <el-input
          v-model="followContent"
          placeholder="填写跟进内容，如：电话沟通偏好干红"
          class="!w-420px"
        />
        <el-button type="primary" class="ml-8px" @click="addFollowRecord">添加</el-button>
      </div>
      <el-timeline>
        <el-timeline-item
          v-for="item in archive.followList"
          :key="item.id"
          :timestamp="formatDate(item.createTime)"
        >
          {{ item.content }}
        </el-timeline-item>
      </el-timeline>
    </div>
  </el-card>

  <el-dialog v-model="tagVisible" title="人工打标" width="520px">
    <el-select v-model="selectedTagIds" multiple filterable placeholder="选择标签" class="w-full">
      <el-option v-for="tag in allTags" :key="tag.id" :label="tag.name" :value="tag.id" />
    </el-select>
    <template #footer>
      <el-button @click="tagVisible = false">取消</el-button>
      <el-button type="primary" @click="submitTags">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="profileVisible" title="编辑会员画像答案" width="640px">
    <el-form v-loading="profileLoading" label-width="110px">
      <el-empty v-if="profileQuestions.length === 0" description="暂无启用中的资料题目" />
      <el-form-item v-for="question in profileQuestions" :key="question.id" :label="question.title">
        <el-checkbox-group v-if="question.type === 2" v-model="profileAnswers[question.id]">
          <el-checkbox
            v-for="option in question.options"
            :key="option.id"
            :value="option.id"
            :label="option.label"
          />
        </el-checkbox-group>
        <el-radio-group v-else v-model="profileAnswers[question.id]">
          <el-radio v-for="option in question.options" :key="option.id" :value="option.id">
            {{ option.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="profileVisible = false">取消</el-button>
      <el-button type="primary" :loading="profileSaving" @click="submitProfile">保存</el-button>
    </template>
  </el-dialog>

  <!-- 表单弹窗：添加/修改 -->
  <UserForm ref="formRef" @success="getUserData(id)" />
</template>
<script lang="ts" setup>
import { parseId } from '@/utils/id'

import * as WalletApi from '@/api/pay/wallet/balance'
import * as UserApi from '@/api/member/user'
import { useTagsViewStore } from '@/store/modules/tagsView'
import UserForm from '@/views/member/user/UserForm.vue'
import UserAccountInfo from './UserAccountInfo.vue'
import UserAddressList from './UserAddressList.vue'
import UserBasicInfo from './UserBasicInfo.vue'
import UserBrokerageList from './UserBrokerageList.vue'
import UserCouponList from './UserCouponList.vue'
import UserExperienceRecordList from './UserExperienceRecordList.vue'
import UserOrderList from './UserOrderList.vue'
import UserPointList from './UserPointList.vue'
import UserSignList from './UserSignList.vue'
import UserFavoriteList from './UserFavoriteList.vue'
import UserAfterSaleList from './UserAftersaleList.vue'
import UserBalanceList from './UserBalanceList.vue'
import { CardTitle } from '@/components/Card/index'
import * as ArchiveApi from '@/api/member/archive'
import * as TagApi from '@/api/member/tag'
import * as ProfileApi from '@/api/member/profile'
import { ElMessage } from 'element-plus'
import { formatDate } from '@/utils/formatTime'

defineOptions({ name: 'MemberDetail' })

const loading = ref(true) // 加载中
const user = ref<UserApi.UserVO>({} as UserApi.UserVO)

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string) => {
  formRef.value.open(type, id)
}

/** 获得用户 */
const getUserData = async (id: number) => {
  loading.value = true
  try {
    user.value = await UserApi.getUser(id)
  } finally {
    loading.value = false
  }
}

// ========== 会员档案（PRD B04） ==========
const archive = ref<any>({ tags: [], answers: [], followList: [] })
const allTags = ref<any[]>([])
const tagVisible = ref(false)
const selectedTagIds = ref<number[]>([])
const followContent = ref('')

const loadArchive = async () => {
  archive.value = (await ArchiveApi.getArchive(id)) || { tags: [], answers: [], followList: [] }
}
const openTagDialog = async () => {
  allTags.value = (await TagApi.getSimpleTagList()) || []
  selectedTagIds.value = (archive.value.tags || []).map((tag: any) => tag.id)
  tagVisible.value = true
}
const submitTags = async () => {
  await ArchiveApi.assignTags(id, selectedTagIds.value)
  ElMessage.success('打标成功')
  tagVisible.value = false
  await loadArchive()
}
const removeTag = async (tagId: number) => {
  await ArchiveApi.removeUserTag(id, tagId)
  ElMessage.success('已移除标签')
  await loadArchive()
}
const addFollowRecord = async () => {
  if (!followContent.value.trim()) {
    ElMessage.warning('请填写跟进内容')
    return
  }
  await ArchiveApi.addFollow({ userId: id, content: followContent.value.trim() })
  ElMessage.success('已添加跟进记录')
  followContent.value = ''
  await loadArchive()
}

// 编辑会员画像答案
const profileVisible = ref(false)
const profileLoading = ref(false)
const profileSaving = ref(false)
const profileQuestions = ref<any[]>([])
const profileAnswers = ref<Record<number, any>>({})

const openProfileDialog = async () => {
  profileVisible.value = true
  profileLoading.value = true
  try {
    const [questions, answers] = await Promise.all([
      ProfileApi.getQuestionList(),
      ProfileApi.getMemberProfileAnswers(id)
    ])
    profileQuestions.value = questions || []
    const nextAnswers: Record<number, any> = {}
    for (const question of profileQuestions.value) {
      const selected = (answers || {})[question.id] || []
      nextAnswers[question.id] = question.type === 2 ? [...selected] : selected[0]
    }
    profileAnswers.value = nextAnswers
  } finally {
    profileLoading.value = false
  }
}

const submitProfile = async () => {
  const answers = profileQuestions.value
    .map((question) => {
      const value = profileAnswers.value[question.id]
      const optionIds = Array.isArray(value) ? value : value ? [value] : []
      return { questionId: question.id, optionIds }
    })
    .filter((item) => item.optionIds.length > 0)
  profileSaving.value = true
  try {
    await ProfileApi.updateMemberProfileAnswers(id, answers)
    ElMessage.success('画像答案已更新')
    profileVisible.value = false
    await loadArchive()
  } finally {
    profileSaving.value = false
  }
}

/** 初始化 */
const { currentRoute } = useRouter() // 路由
const { delView } = useTagsViewStore() // 视图操作
const route = useRoute()
const id = parseId(route.params.id) as number
/* 用户钱包相关信息 */
const WALLET_INIT_DATA = {
  balance: 0,
  totalExpense: 0,
  totalRecharge: 0
} as WalletApi.WalletVO // 钱包初始化数据
const wallet = ref<WalletApi.WalletVO>(WALLET_INIT_DATA) // 钱包信息

/** 查询用户钱包信息 */
const getUserWallet = async () => {
  if (!id) {
    wallet.value = WALLET_INIT_DATA
    return
  }
  const params = { userId: id }
  wallet.value = (await WalletApi.getWallet(params)) || WALLET_INIT_DATA
}

onMounted(() => {
  if (!id) {
    ElMessage.warning('参数错误，会员编号不能为空！')
    delView(unref(currentRoute))
    return
  }
  getUserData(id)
  getUserWallet()
  loadArchive()
})
</script>
<style lang="css" scoped>
.detail-info-item:first-child {
  padding-left: 0 !important;
}

/* first-child 不生效有没有大佬给看下q.q */
.detail-info-item:nth-child(2) {
  padding-right: 0 !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
