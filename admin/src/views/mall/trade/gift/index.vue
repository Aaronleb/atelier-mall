<template>
  <!-- 搜索区：送礼人 / 收礼人双维度筛选 -->
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="88px"
    >
      <el-form-item label="送礼人 ID" prop="payerUserId">
        <el-input
          v-model.number="queryParams.payerUserId"
          class="!w-200px"
          clearable
          placeholder="付款会员编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="收礼人 ID" prop="receiverUserId">
        <el-input
          v-model.number="queryParams.receiverUserId"
          class="!w-200px"
          clearable
          placeholder="收礼会员编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="订单编号" prop="orderId">
        <el-input
          v-model.number="queryParams.orderId"
          class="!w-200px"
          clearable
          placeholder="交易订单 ID"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="订单流水号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          class="!w-220px"
          clearable
          placeholder="请输入订单流水号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="礼赠状态" prop="giftStatus">
        <el-select
          v-model="queryParams.giftStatus"
          class="!w-180px"
          clearable
          placeholder="请选择状态"
        >
          <el-option
            v-for="item in GIFT_STATUS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="礼赠积分" prop="pointGrantStatus">
        <el-select
          v-model="queryParams.pointGrantStatus"
          class="!w-180px"
          clearable
          placeholder="积分状态"
        >
          <el-option
            v-for="item in POINT_GRANT_STATUS_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-260px"
          end-placeholder="结束时间"
          start-placeholder="开始时间"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
        <el-button
          v-hasPermi="GIFT_PERMISSION.UPDATE"
          plain
          type="warning"
          @click="handleBatchTimeout"
        >
          <Icon class="mr-5px" icon="ep:timer" />
          执行批量超时扫描
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表区 -->
  <ContentWrap>
    <div class="overflow-x-auto">
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column align="center" label="订单ID" prop="orderId" width="90" />
        <el-table-column align="center" label="订单流水号" min-width="180" prop="orderNo" />
        <el-table-column align="center" label="商品信息" min-width="180">
          <template #default="{ row }">
            <div class="font-medium">{{ row.spuName || '-' }}</div>
            <div class="text-xs text-gray-500">
              数量 × {{ row.productCount || 1 }} ｜ 实付 ¥{{ formatFen(row.payPrice) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column align="center" label="送礼人（付款方）" min-width="140">
          <template #default="{ row }">
            <div>ID: {{ row.payerUserId }}</div>
            <div class="text-xs text-gray-500">{{ row.payerNickname || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column align="center" label="收礼人（收礼方）" min-width="220">
          <template #default="{ row }">
            <template v-if="row.receiverUserId || row.receiverName">
              <div>ID: {{ row.receiverUserId || '免登领取' }}</div>
              <div class="text-xs text-gray-500">
                {{ row.receiverName || row.receiverNickname || '-' }} {{ row.receiverMobile || '' }}
              </div>
              <div v-if="row.receiverDetailAddress" class="text-xs text-gray-500 mt-2px">
                收货地址：{{ row.receiverDetailAddress }}
              </div>
            </template>
            <span v-else class="text-gray-400">待领取</span>
          </template>
        </el-table-column>
        <el-table-column align="center" label="礼赠状态" width="110">
          <template #default="{ row }">
            <el-tag :type="giftStatusMeta(row.giftStatus).tagType">
              {{ giftStatusMeta(row.giftStatus).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column align="center" label="发货 / 退款状态" min-width="160">
          <template #default="{ row }">
            <div>物流：{{ row.logisticsNo || '未发货' }}</div>
            <div class="text-xs text-gray-500">
              退款：{{ ORDER_REFUND_STATUS_MAP[row.refundStatus ?? 0] || '未退款' }}
              <span v-if="row.refundPrice && row.refundPrice > 0">
                (¥{{ formatFen(row.refundPrice) }})
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column align="center" label="礼赠积分归属" min-width="150">
          <template #default="{ row }">
            <el-tag :type="pointStatusMeta(row.pointGrantStatus).tagType" size="small">
              {{ pointStatusMeta(row.pointGrantStatus).label }}
            </el-tag>
            <div class="text-xs text-gray-500 mt-1">
              归属：{{ row.pointOwner || 'PENDING_CONFIRM' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column align="center" label="领取截止时间" prop="expireTime" width="170" />
        <el-table-column
          align="center"
          label="备注/审计说明"
          min-width="160"
          prop="remark"
          show-overflow-tooltip
        />
        <el-table-column align="center" fixed="right" label="操作" width="180">
          <template #default="{ row }">
            <el-button
              v-if="row.giftStatus === GIFT_STATUS.UNCLAIMED"
              v-hasPermi="GIFT_PERMISSION.UPDATE"
              link
              type="warning"
              @click="handleManualAction(row, 'timeout')"
            >
              手工超时
            </el-button>
            <el-button
              v-if="
                row.giftStatus === GIFT_STATUS.UNCLAIMED || row.giftStatus === GIFT_STATUS.UNPAID
              "
              v-hasPermi="GIFT_PERMISSION.UPDATE"
              link
              type="danger"
              @click="handleManualAction(row, 'cancel')"
            >
              手工取消
            </el-button>
            <span
              v-if="
                row.giftStatus !== GIFT_STATUS.UNCLAIMED && row.giftStatus !== GIFT_STATUS.UNPAID
              "
              class="text-xs text-gray-400"
            >
              终态已锁定
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>
</template>

<script lang="ts" setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessageBox } from 'element-plus'
import * as GiftApi from '@/api/mall/trade/gift'
import type { TradeGiftPageReqVO, TradeGiftVO } from '@/api/mall/trade/gift'
import {
  GIFT_PERMISSION,
  GIFT_STATUS,
  GIFT_STATUS_OPTIONS,
  ORDER_REFUND_STATUS_MAP,
  POINT_GRANT_STATUS_OPTIONS
} from './const'

defineOptions({ name: 'TradeGift' })

const message = useMessage()
const loading = ref(false)
const total = ref(0)
const list = ref<TradeGiftVO[]>([])
const queryFormRef = ref()

const queryParams = reactive<TradeGiftPageReqVO>({
  pageNo: 1,
  pageSize: 10,
  payerUserId: undefined,
  receiverUserId: undefined,
  orderId: undefined,
  orderNo: undefined,
  giftStatus: undefined,
  pointGrantStatus: undefined,
  createTime: undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await GiftApi.getGiftPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const handleBatchTimeout = async () => {
  await message.confirm('确认立即执行一次超时未领取礼赠订单扫描并自动退款吗？')
  const count = await GiftApi.triggerBatchTimeout()
  message.success(`扫描完成，本次共处理 ${count} 笔超时礼赠订单`)
  await getList()
}

const handleManualAction = async (row: TradeGiftVO, mode: 'timeout' | 'cancel') => {
  const title = mode === 'timeout' ? '手工触发礼赠超时退款' : '手工取消礼赠订单'
  const placeholder =
    mode === 'timeout'
      ? '请输入触发超时处理的原因（将写入审计日志）'
      : '请输入手工取消的原因（将写入审计日志）'
  try {
    const { value } = await ElMessageBox.prompt(
      `订单 #${row.orderId}（送礼人 ${row.payerUserId}）将执行【${title}】，该操作不可逆，请填写原因：`,
      title,
      {
        confirmButtonText: '确认执行',
        cancelButtonText: '取消',
        inputPlaceholder: placeholder,
        inputValidator: (val) => (val && val.trim().length > 0 ? true : '操作原因不能为空')
      }
    )
    const req = { orderId: row.orderId, reason: value.trim() }
    if (mode === 'timeout') {
      await GiftApi.manualTimeoutGift(req)
    } else {
      await GiftApi.manualCancelGift(req)
    }
    message.success(`${title}执行成功，已记录审计日志`)
    await getList()
  } catch {
    // 用户取消二次确认
  }
}

const giftStatusMeta = (status: string) => {
  return (
    GIFT_STATUS_OPTIONS.find((item) => item.value === status) || {
      label: status || '未知',
      tagType: 'info' as const
    }
  )
}

const pointStatusMeta = (status: string) => {
  return (
    POINT_GRANT_STATUS_OPTIONS.find((item) => item.value === status) || {
      label: status || '未知',
      tagType: 'info' as const
    }
  )
}

const formatFen = (fen?: number) => {
  return ((fen || 0) / 100).toFixed(2)
}

onMounted(() => {
  getList()
})
</script>
