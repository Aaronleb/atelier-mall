<template>
  <doc-alert title="【交易】分销返佣" url="https://doc.iocoder.cn/mall/trade-brokerage/" />

  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="用户编号" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入用户编号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="提现类型" prop="type">
        <el-select
          v-model="queryParams.type"
          placeholder="请选择提现类型"
          clearable
          class="!w-240px"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.BROKERAGE_WITHDRAW_TYPE)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="账号" prop="userAccount">
        <el-input
          v-model="queryParams.userAccount"
          placeholder="请输入账号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="真实名字" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="请输入真实名字"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="提现银行" prop="bankName">
        <el-select
          v-model="queryParams.bankName"
          placeholder="请选择提现银行"
          clearable
          class="!w-240px"
        >
          <el-option
            v-for="dict in getStrDictOptions(DICT_TYPE.BROKERAGE_BANK_NAME)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable class="!w-240px">
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.BROKERAGE_WITHDRAW_STATUS)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="申请时间" prop="createTime">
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
      <el-form-item label="结算批次" prop="settleBatchNo">
        <el-input
          v-model="queryParams.settleBatchNo"
          placeholder="请输入财务结算批次号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          v-hasPermi="['trade:brokerage-withdraw:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出结算对账单
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column label="编号" align="left" prop="id" min-width="60px" />
      <el-table-column label="用户信息" align="left" min-width="120px">
        <template #default="scope">
          <div>编号：{{ scope.row.userId }}</div>
          <div>昵称：{{ scope.row.userNickname }}</div>
        </template>
      </el-table-column>
      <el-table-column label="提现金额" align="left" prop="price" min-width="80px">
        <template #default="scope">
          <div>金　额：￥{{ fenToYuan(scope.row.price) }}</div>
          <div>手续费：￥{{ fenToYuan(scope.row.feePrice) }}</div>
        </template>
      </el-table-column>
      <el-table-column label="提现方式" align="left" prop="type" min-width="80px">
        <template #default="scope">
          <dict-tag :type="DICT_TYPE.BROKERAGE_WITHDRAW_TYPE" :value="scope.row.type" />
        </template>
      </el-table-column>
      <el-table-column label="提现信息" align="left" min-width="120px">
        <template #default="scope">
          <div v-if="scope.row.type === BrokerageWithdrawTypeEnum.WALLET.type">-</div>
          <div v-else>
            <div v-if="scope.row.userAccount">账号：{{ scope.row.userAccount }}</div>
            <div v-if="scope.row.userName">真实姓名：{{ scope.row.userName }}</div>
          </div>
          <template v-if="scope.row.type === BrokerageWithdrawTypeEnum.BANK.type">
            <div>
              银行名称：
              <dict-tag :type="DICT_TYPE.BROKERAGE_BANK_NAME" :value="scope.row.bankName" />
            </div>
            <div>开户地址：{{ scope.row.bankAddress }}</div>
          </template>
          <div v-if="scope.row.qrCodeUrl" class="mt-2">
            <div>收款码：</div>
            <el-image
              :src="scope.row.qrCodeUrl"
              class="h-40px w-40px"
              :preview-src-list="[scope.row.qrCodeUrl]"
              preview-teleported
            />
          </div>
        </template>
      </el-table-column>
      <el-table-column
        label="申请时间"
        align="left"
        prop="createTime"
        :formatter="dateFormatter"
        width="180px"
      />
      <el-table-column label="备注" align="left" prop="remark" />
      <el-table-column label="状态与结算" align="left" prop="status" min-width="180px">
        <template #default="scope">
          <dict-tag :type="DICT_TYPE.BROKERAGE_WITHDRAW_STATUS" :value="scope.row.status" />
          <div v-if="scope.row.statusCode" class="text-xs text-gray-500">
            状态码：{{ scope.row.statusCode }}
          </div>
          <div v-if="scope.row.auditTime" class="text-xs">
            审核：{{ scope.row.auditor || '-' }} / {{ formatDate(scope.row.auditTime) }}
          </div>
          <div v-if="scope.row.auditReason" class="text-xs">
            审核原因：{{ scope.row.auditReason }}
          </div>
          <div v-if="scope.row.settleBatchNo" class="text-xs text-blue-600">
            批次：{{ scope.row.settleBatchNo }}
          </div>
          <div v-if="scope.row.settleReceiptNo" class="text-xs text-green-600">
            回执：{{ scope.row.settleReceiptNo }}
          </div>
          <!-- 提现/结算失败原因 -->
          <div
            v-if="scope.row.settleFailReason || scope.row.transferErrorMsg"
            class="text-xs text-red-500"
          >
            失败原因：{{ scope.row.settleFailReason || scope.row.transferErrorMsg }}
            <span v-if="scope.row.balanceRestored">（余额已恢复）</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="left" width="180px" fixed="right">
        <template #default="scope">
          <template
            v-if="
              scope.row.status === BrokerageWithdrawStatusEnum.AUDITING.status &&
              !scope.row.payTransferId
            "
          >
            <el-button
              link
              type="primary"
              @click="handleApprove(scope.row.id)"
              v-hasPermi="['trade:brokerage-withdraw:audit']"
            >
              审核通过
            </el-button>
            <el-button
              link
              type="danger"
              @click="openForm(scope.row.id)"
              v-hasPermi="['trade:brokerage-withdraw:audit']"
            >
              驳回
            </el-button>
          </template>
          <template v-if="scope.row.status === BrokerageWithdrawStatusEnum.AUDIT_SUCCESS.status">
            <el-button
              link
              type="success"
              @click="openSettleSuccess(scope.row)"
              v-hasPermi="['trade:brokerage-withdraw:settle']"
            >
              确认打款
            </el-button>
            <el-button
              link
              type="danger"
              @click="openSettleFail(scope.row)"
              v-hasPermi="['trade:brokerage-withdraw:settle']"
            >
              结算失败
            </el-button>
          </template>
          <template v-if="scope.row.status === BrokerageWithdrawStatusEnum.WITHDRAW_FAIL.status">
            <el-button
              link
              type="warning"
              @click="handleRetryTransfer(scope.row.id)"
              v-hasPermi="['trade:brokerage-withdraw:audit']"
            >
              重新发起
            </el-button>
          </template>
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
  <BrokerageWithdrawRejectForm ref="formRef" @success="getList" />

  <!-- 财务结算弹窗（审核与结算分离） -->
  <el-dialog
    v-model="settleDialog.visible"
    :title="settleDialog.mode === 'success' ? '财务确认打款成功' : '记录结算失败'"
    width="460px"
  >
    <el-form label-width="110px">
      <el-form-item label="提现单号">#{{ settleDialog.id }}</el-form-item>
      <el-form-item label="财务结算批次">
        <el-input v-model="settleDialog.settleBatchNo" placeholder="如 BATCH-20261209-01" />
      </el-form-item>
      <el-form-item v-if="settleDialog.mode === 'success'" label="打款回执单号" required>
        <el-input
          v-model="settleDialog.settleReceiptNo"
          placeholder="必填，第三方真实转账回执单号"
        />
      </el-form-item>
      <template v-else>
        <el-form-item label="失败原因" required>
          <el-input
            v-model="settleDialog.failReason"
            type="textarea"
            :rows="3"
            placeholder="请输入打款失败原因"
          />
        </el-form-item>
        <el-form-item label="恢复可提余额">
          <el-switch
            v-model="settleDialog.restoreBalance"
            active-text="恢复余额"
            inactive-text="保持冻结"
          />
        </el-form-item>
      </template>
    </el-form>
    <template #footer>
      <el-button @click="settleDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="settleDialog.loading" @click="submitSettle"
        >确认提交</el-button
      >
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions, getStrDictOptions } from '@/utils/dict'
import { dateFormatter, formatDate } from '@/utils/formatTime'
import download from '@/utils/download'
import * as BrokerageWithdrawApi from '@/api/mall/trade/brokerage/withdraw'
import BrokerageWithdrawRejectForm from './BrokerageWithdrawRejectForm.vue'
import { BrokerageWithdrawStatusEnum, BrokerageWithdrawTypeEnum } from '@/utils/constants'
import { fenToYuan } from '@/utils'

defineOptions({ name: 'BrokerageWithdraw' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗
const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  userId: null,
  type: undefined,
  userName: null,
  userAccount: null,
  bankName: undefined,
  status: undefined,
  settleBatchNo: undefined,
  auditReason: null,
  auditTime: [],
  remark: null,
  createTime: []
})
const queryFormRef = ref() // 搜索的表单

const settleDialog = reactive({
  visible: false,
  loading: false,
  mode: 'success' as 'success' | 'fail',
  id: 0,
  settleBatchNo: '',
  settleReceiptNo: '',
  failReason: '',
  restoreBalance: true
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await BrokerageWithdrawApi.getBrokerageWithdrawPage(queryParams)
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
const openForm = (id: number) => {
  formRef.value.open(id)
}

/** 审核通过 */
const handleApprove = async (id: number) => {
  try {
    loading.value = true
    await message.confirm('确定要审核通过吗？')
    await BrokerageWithdrawApi.approveBrokerageWithdraw(id)
    await message.success(t('common.success'))
    await getList()
  } finally {
    loading.value = false
  }
}

/** 重新转账 */
const handleRetryTransfer = async (id: number) => {
  try {
    loading.value = true
    await message.confirm('确定要重新转账吗？')
    await BrokerageWithdrawApi.approveBrokerageWithdraw(id)
    await message.success(t('common.success'))
    await getList()
  } finally {
    loading.value = false
  }
}

/** 导出财务对账单 */
const handleExport = async () => {
  const data = await BrokerageWithdrawApi.exportBrokerageWithdraw(queryParams)
  download.excel(data, '团长佣金提现结算对账单.xls')
}

/** 打开确认打款弹窗 */
const openSettleSuccess = (row: any) => {
  settleDialog.mode = 'success'
  settleDialog.id = row.id
  settleDialog.settleBatchNo = row.settleBatchNo || ''
  settleDialog.settleReceiptNo = ''
  settleDialog.visible = true
}

/** 打开结算失败弹窗 */
const openSettleFail = (row: any) => {
  settleDialog.mode = 'fail'
  settleDialog.id = row.id
  settleDialog.settleBatchNo = row.settleBatchNo || ''
  settleDialog.failReason = ''
  settleDialog.restoreBalance = true
  settleDialog.visible = true
}

/** 提交财务结算结果 */
const submitSettle = async () => {
  if (settleDialog.mode === 'success' && !settleDialog.settleReceiptNo.trim()) {
    message.warning('结算成功必须填写第三方真实打款回执单号')
    return
  }
  if (settleDialog.mode === 'fail' && !settleDialog.failReason.trim()) {
    message.warning('请填写结算失败原因')
    return
  }
  settleDialog.loading = true
  try {
    if (settleDialog.mode === 'success') {
      await BrokerageWithdrawApi.settleWithdrawSuccess({
        id: settleDialog.id,
        settleBatchNo: settleDialog.settleBatchNo.trim(),
        settleReceiptNo: settleDialog.settleReceiptNo.trim()
      })
      message.success('已确认结算打款成功')
    } else {
      await BrokerageWithdrawApi.settleWithdrawFail({
        id: settleDialog.id,
        settleBatchNo: settleDialog.settleBatchNo.trim(),
        failReason: settleDialog.failReason.trim(),
        restoreBalance: settleDialog.restoreBalance
      })
      message.success('已记录结算失败')
    }
    settleDialog.visible = false
    await getList()
  } finally {
    settleDialog.loading = false
  }
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
