<template>
  <view class="v2-page checkout-apple-page">
    <s-layout
      title="确认订单"
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
    >
    <s-state-view
      v-if="state.viewStatus === 'loading'"
      status="loading"
      title="正在确认订单…"
      description="正在核对商品、库存与金额，请稍候"
      full-height
    />
    <s-state-view
      v-else-if="state.viewStatus === 'error'"
      status="error"
      title="暂时无法确认订单"
      description="商品或配送信息可能已变化，请重新加载；如仍失败，请返回商品页重新选择"
      action-text="重新加载"
      full-height
      @retry="retrySettlement"
    />
    <template v-else>
      <!-- 头部地址选择【配送地址】【自提地址】 -->
      <AddressSelection v-model="addressState" />

      <!-- 商品信息 -->
      <view class="order-card-box ss-m-b-14">
        <s-goods-item
          v-for="item in state.orderInfo.items"
          :key="item.skuId"
          :img="item.picUrl"
          :title="item.spuName"
          :skuText="item.properties.map((property) => property.valueName).join(' ')"
          :price="item.price"
          :num="item.count"
          marginBottom="10"
        />
        <view class="order-item ss-flex ss-col-center ss-row-between ss-p-x-20 bg-white ss-r-10">
          <view class="item-title">订单备注</view>
          <view class="ss-flex ss-col-center">
            <uni-easyinput
              maxlength="20"
              placeholder="建议留言前先与商家沟通"
              v-model="state.orderPayload.remark"
              :inputBorder="false"
              :clearable="false"
            />
          </view>
        </view>
      </view>

      <!-- 价格信息 -->
      <view class="bg-white total-card-box ss-p-20 ss-m-b-14 ss-r-10">
        <view class="total-box-content border-bottom">
          <view class="order-item ss-flex ss-col-center ss-row-between">
            <view class="item-title">商品金额</view>
            <view class="ss-flex ss-col-center">
              <text class="item-value ss-m-r-24">
                ￥{{ fen2yuan(state.orderInfo.price.totalPrice) }}
              </text>
            </view>
          </view>
          <view
            v-if="state.orderPayload.pointActivityId"
            class="order-item ss-flex ss-col-center ss-row-between"
          >
            <view class="item-title">兑换积分</view>
            <view class="ss-flex ss-col-center">
              <image
                :src="sheep.$url.static('/static/img/shop/goods/score1.svg')"
                class="score-img"
              />
              <text class="item-value ss-m-r-24">
                {{ state.orderInfo.usePoint }}
              </text>
            </view>
          </view>
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="state.orderInfo.type === 0 || state.orderPayload.pointActivityId"
          >
            <view class="item-title">积分抵扣（100积分=10元）</view>
            <view class="ss-flex ss-col-center">
              {{
                state.pointStatus || state.orderPayload.pointActivityId ? '剩余积分' : '可用积分'
              }}
              <image
                :src="sheep.$url.static('/static/img/shop/goods/score1.svg')"
                class="score-img"
              />
              <text class="item-value ss-m-r-24">
                {{
                  state.pointStatus || state.orderPayload.pointActivityId
                    ? (state.orderInfo.totalPoint || 0) - (state.orderInfo.usePoint || 0)
                    : state.orderInfo.totalPoint || 0
                }}
              </text>
              <checkbox-group @change="changeIntegral" v-if="!state.orderPayload.pointActivityId">
                <checkbox
                  color="#263b32"
                  :checked="state.pointStatus"
                  :disabled="!state.orderInfo.totalPoint || state.orderInfo.totalPoint <= 0"
                />
              </checkbox-group>
            </view>
          </view>
          <!-- 安全态：mall_v2_rule_config.frozen=0 时后端会拦截积分抵扣，需明确告知用户而不是静默不生效 -->
          <view
            class="order-item point-tip"
            v-if="
              state.pointStatus &&
              !(state.orderInfo.price && state.orderInfo.price.pointPrice > 0)
            "
          >
            <text class="text-gray ss-font-24">
              积分抵扣待运营确认后生效，本单暂不参与抵扣
            </text>
          </view>
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="
              state.pointStatus && state.orderInfo.price && state.orderInfo.price.pointPrice > 0
            "
          >
            <view class="item-title"
              >本单积分抵扣金额（使用 {{ state.orderInfo.usePoint || 0 }} 积分）</view
            >
            <view class="ss-flex ss-col-center">
              <text class="item-value text-red ss-m-r-24">
                -￥{{ fen2yuan(state.orderInfo.price.pointPrice) }}
              </text>
            </view>
          </view>
          <!-- 快递配置时，信息的展示 -->
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="addressState.deliveryType === 1"
          >
            <view class="item-title">运费</view>
            <view class="ss-flex ss-col-center">
              <text class="item-value ss-m-r-24" v-if="state.orderInfo.price.deliveryPrice > 0">
                +￥{{ fen2yuan(state.orderInfo.price.deliveryPrice) }}
              </text>
              <view class="item-value ss-m-r-24" v-else>免运费</view>
            </view>
          </view>
          <!-- 门店自提时，需要填写姓名和手机号 -->
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="addressState.deliveryType === 2"
          >
            <view class="item-title">联系人</view>
            <view class="ss-flex ss-col-center">
              <uni-easyinput
                maxlength="20"
                placeholder="请填写您的联系姓名"
                v-model="addressState.receiverName"
                :inputBorder="false"
                :clearable="false"
              />
            </view>
          </view>
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="addressState.deliveryType === 2"
          >
            <view class="item-title">联系电话</view>
            <view class="ss-flex ss-col-center">
              <uni-easyinput
                maxlength="20"
                placeholder="请填写您的联系电话"
                v-model="addressState.receiverMobile"
                :inputBorder="false"
                :clearable="false"
              />
            </view>
          </view>
          <!-- 优惠劵：只有 type = 0 普通订单（非拼团、秒杀、砍价），才可以使用优惠劵 -->
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="state.orderInfo.type === 0"
          >
            <view class="item-title">优惠券</view>
            <view class="ss-flex ss-col-center" @tap="state.showCoupon = true">
              <text class="item-value text-red" v-if="state.orderPayload.couponId > 0">
                -￥{{ fen2yuan(state.orderInfo.price.couponPrice) }}
              </text>
              <text
                class="item-value"
                :class="
                  state.couponInfo.filter((coupon) => coupon.match).length > 0
                    ? 'text-red'
                    : 'text-disabled'
                "
                v-else
              >
                {{
                  state.couponInfo.filter((coupon) => coupon.match).length > 0
                    ? state.couponInfo.filter((coupon) => coupon.match).length + ' 张可用'
                    : '暂无可用优惠券'
                }}
              </text>
              <text class="_icon-forward item-icon" />
            </view>
          </view>
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="state.orderInfo.price.discountPrice > 0"
          >
            <view class="item-title">活动优惠</view>
            <view class="ss-flex ss-col-center" @tap="state.showDiscount = true">
              <text class="item-value text-red">
                -￥{{ fen2yuan(state.orderInfo.price.discountPrice) }}
              </text>
              <text class="_icon-forward item-icon" />
            </view>
          </view>
          <view
            class="order-item ss-flex ss-col-center ss-row-between"
            v-if="state.orderInfo.price.vipPrice > 0"
          >
            <view class="item-title">会员优惠</view>
            <view class="ss-flex ss-col-center">
              <text class="item-value text-red">
                -￥{{ fen2yuan(state.orderInfo.price.vipPrice) }}
              </text>
            </view>
          </view>
        </view>
        <view class="total-box-footer ss-font-28 ss-flex ss-row-right ss-col-center ss-m-r-28">
          <view class="total-num ss-m-r-20">
            共{{ state.orderInfo.items.reduce((acc, item) => acc + item.count, 0) }}件
          </view>
          <view>合计：</view>
          <view class="total-num text-red"> ￥{{ fen2yuan(state.orderInfo.price.payPrice) }}</view>
        </view>
      </view>

      <!-- 选择优惠券弹框 -->
      <s-coupon-select
        v-model="state.couponInfo"
        :show="state.showCoupon"
        @confirm="onSelectCoupon"
        @close="state.showCoupon = false"
      />

      <!-- 满额折扣弹框 -->
      <s-discount-list
        v-model="state.orderInfo"
        :show="state.showDiscount"
        @close="state.showDiscount = false"
      />

      <!-- 礼赠（V2 FR-060） -->
      <view class="bg-white ss-p-20 ss-m-b-14 ss-r-10">
        <view class="order-item ss-flex ss-col-center ss-row-between">
          <view class="item-title">送给好友（礼赠）</view>
          <switch
            :checked="state.giftFlag"
            color="#263b32"
            style="transform: scale(0.8)"
            @change="(e) => (state.giftFlag = e.detail.value)"
          />
        </view>
        <view v-if="state.giftFlag">
          <view class="gift-tip ss-font-24 text-gray ss-m-t-6">
            付款后可分享对应礼物卡片给好友，收礼人填写收货地址后由品牌发货（双方隐私隔离）。
          </view>
          <view class="ss-m-t-12">
            <uni-easyinput
              v-model="state.giftMessage"
              maxlength="50"
              placeholder="写一句祝福语（选填）"
              :inputBorder="false"
            />
          </view>
          <view class="ss-m-t-8">
            <uni-easyinput
              v-model="state.giftRecipientMobile"
              maxlength="11"
              type="number"
              placeholder="收礼人手机号（选填，仅用于履约提醒）"
              :inputBorder="false"
            />
          </view>
        </view>
      </view>

      <!-- 成年确认与协议（V2 交易校验独立组件：含客户端幂等键与防连点锁） -->
      <TradeCheckoutGuard ref="checkoutGuardRef" v-model="state.adultConfirmed" />

      <!-- 底部 -->
      <su-fixed bottom :opacity="false" bg="bg-white" placeholder :noFixed="false" :index="200">
        <view class="footer-box border-top ss-flex ss-row-between ss-p-x-20 ss-col-center">
          <view class="total-box-footer ss-flex ss-col-center">
            <view class="total-num ss-font-30 text-red">
              ￥{{ fen2yuan(state.orderInfo.price.payPrice) }}
            </view>
          </view>
          <button
            class="ss-reset-button submit-btn"
            :disabled="state.viewStatus !== 'ready'"
            @tap="onConfirm"
          >
            提交订单
          </button>
        </view>
      </su-fixed>
    </template>
    </s-layout>
  </view>
</template>

<script setup>
  import { reactive, ref, watch } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';
  import AddressSelection from '@/pages/order/addressSelection.vue';
  import TradeCheckoutGuard from '@/pages/order/components/TradeCheckoutGuard.vue';
  import sheep from '@/sheep';
  import OrderApi from '@/sheep/api/trade/order';
  import TradeConfigApi from '@/sheep/api/trade/config';
  import { fen2yuan } from '@/sheep/hooks/useGoods';
  import { DeliveryTypeEnum } from '@/sheep/helper/const';

  const checkoutGuardRef = ref(null);
  let settlementRequestId = 0;

  const state = reactive({
    orderPayload: {},
    viewStatus: 'loading',
    orderInfo: {
      items: [], // 商品项列表
      price: {}, // 价格信息
    },
    showCoupon: false, // 是否展示优惠劵
    couponInfo: [], // 优惠劵列表
    showDiscount: false, // 是否展示营销活动
    // ========== 积分 ==========
    pointStatus: false, //是否使用积分
    // ========== 礼赠与合规 ==========
    giftFlag: false, // 是否礼赠
    giftMessage: '', // 赠言
    giftRecipientMobile: '', // 收礼人手机号
    adultConfirmed: false, // 是否已完成成年确认
  });

  // 打开用户协议 / 隐私政策
  function openAgreement(type) {
    sheep.$router.go('/pages/public/agreement', { type });
  }

  const addressState = ref({
    addressInfo: {}, // 选择的收货地址
    deliveryType: undefined, // 收货方式：1-快递配送，2-门店自提
    isPickUp: true, // 门店自提是否开启
    pickUpInfo: {}, // 选择的自提门店信息
    receiverName: '', // 收件人名称
    receiverMobile: '', // 收件人手机
  });

  // ========== 积分 ==========
  /**
   * 使用积分抵扣
   */
  const changeIntegral = async () => {
    state.pointStatus = !state.pointStatus;
    await getOrderInfo();
  };

  // 选择优惠券
  async function onSelectCoupon(couponId) {
    state.orderPayload.couponId = couponId;
    await getOrderInfo();
    state.showCoupon = false;
  }

  // 提交订单
  function onConfirm() {
    if (
      state.giftFlag &&
      state.giftRecipientMobile &&
      !/^1(3|4|5|6|7|8|9)\d{9}$/.test(state.giftRecipientMobile)
    ) {
      sheep.$helper.toast('请填写正确的收礼人手机号');
      return;
    }
    if (addressState.value.deliveryType === 2) {
      if (!addressState.value.pickUpInfo.id) {
        sheep.$helper.toast('请选择自提门店地址');
        return;
      }
      if (addressState.value.receiverName === '' || addressState.value.receiverMobile === '') {
        sheep.$helper.toast('请填写联系人或联系人电话');
        return;
      }
      if (!/^[\u4e00-\u9fa5\w]{2,16}$/.test(addressState.value.receiverName)) {
        sheep.$helper.toast('请填写您的真实姓名');
        return;
      }
      if (!/^1(3|4|5|7|8|9|6)\d{9}$/.test(addressState.value.receiverMobile)) {
        sheep.$helper.toast('请填写正确的手机号');
        return;
      }
    }
    // 统一通过 V2 TradeCheckoutGuard 校验成年确认、地址、防连点锁并获取客户端幂等键
    const guard = checkoutGuardRef.value?.validateBeforeSubmit({
      deliveryType: addressState.value.deliveryType,
      addressId: addressState.value.addressInfo?.id,
      giftFlag: state.giftFlag,
      items: state.orderInfo.items,
    });
    if (guard && !guard.ok) {
      sheep.$helper.toast(guard.message);
      return;
    }
    submitOrder(guard?.idempotentKey);
  }

  // 创建订单&跳转
  async function submitOrder(clientRequestId) {
    try {
      const { code, data } = await OrderApi.createOrder({
        items: state.orderPayload.items,
        couponId: state.orderPayload.couponId,
        remark: state.orderPayload.remark,
        adultConfirmed: state.adultConfirmed,
        clientRequestId,
        giftFlag: state.giftFlag,
        giftMessage: state.giftMessage,
        giftRecipientMobile: state.giftRecipientMobile,
        deliveryType: addressState.value.deliveryType,
        addressId: addressState.value.addressInfo.id, // 收件地址编号
        pickUpStoreId: addressState.value.pickUpInfo.id, //自提门店编号
        receiverName: addressState.value.receiverName, // 选择门店自提时，该字段为联系人名
        receiverMobile: addressState.value.receiverMobile, // 选择门店自提时，该字段为联系人手机
        pointStatus: state.pointStatus,
        combinationActivityId: state.orderPayload.combinationActivityId,
        combinationHeadId: state.orderPayload.combinationHeadId,
        seckillActivityId: state.orderPayload.seckillActivityId,
        pointActivityId: state.orderPayload.pointActivityId,
      });
      if (code !== 0) {
        checkoutGuardRef.value?.releaseSubmitLock(false);
        return;
      }
      checkoutGuardRef.value?.releaseSubmitLock(true);
      // 更新购物车列表：只要本次订单包含购物车项，就等待刷新完成，避免返回购物车时仍显示旧数据
      if (state.orderPayload.items.some((item) => Number(item.cartId) > 0)) {
        await sheep.$store('cart').getList();
      }

      // 跳转到支付页面
      if (data.payOrderId && data.payOrderId > 0) {
        sheep.$router.redirect('/pages/pay/index', {
          id: data.payOrderId,
        });
      } else {
        sheep.$router.redirect('/pages/order/detail', {
          id: data.id,
        });
      }
    } catch (e) {
      checkoutGuardRef.value?.releaseSubmitLock(false);
    }
  }

  function hasValidSettlement(data) {
    return Boolean(
      data &&
        Array.isArray(data.items) &&
        data.items.length > 0 &&
        data.price &&
        Number.isFinite(Number(data.price.payPrice)),
    );
  }

  // 检查库存 & 计算订单价格
  async function getOrderInfo() {
    const requestId = ++settlementRequestId;
    let response;
    try {
      response = await OrderApi.settlementOrder({
        items: state.orderPayload.items,
        couponId: state.orderPayload.couponId,
        deliveryType: addressState.value.deliveryType,
        addressId: addressState.value.addressInfo.id, // 收件地址编号
        pickUpStoreId: addressState.value.pickUpInfo.id, //自提门店编号
        receiverName: addressState.value.receiverName, // 选择门店自提时，该字段为联系人名
        receiverMobile: addressState.value.receiverMobile, // 选择门店自提时，该字段为联系人手机
        pointStatus: state.pointStatus,
        combinationActivityId: state.orderPayload.combinationActivityId,
        combinationHeadId: state.orderPayload.combinationHeadId,
        seckillActivityId: state.orderPayload.seckillActivityId,
        pointActivityId: state.orderPayload.pointActivityId,
      });
    } catch (e) {
      if (requestId === settlementRequestId) {
        state.viewStatus = 'error';
      }
      return -1;
    }
    if (requestId !== settlementRequestId) {
      return -1;
    }
    const { data, code } = response;
    if (code !== 0 || !hasValidSettlement(data)) {
      state.viewStatus = 'error';
      return code !== 0 ? code : -1;
    }
    state.orderInfo = data;
    state.viewStatus = 'ready';
    state.couponInfo = data.coupons || [];
    // 设置收货地址
    if (state.orderInfo.address) {
      addressState.value.addressInfo = state.orderInfo.address;
    }
    return code;
  }

  async function settleWithDeliveryFallback() {
    state.viewStatus = 'loading';
    addressState.value.deliveryType = DeliveryTypeEnum.EXPRESS.type;
    let orderCode = await getOrderInfo();
    if (orderCode === 0) {
      return;
    }
    if (addressState.value.isPickUp) {
      addressState.value.deliveryType = DeliveryTypeEnum.PICK_UP.type;
      orderCode = await getOrderInfo();
      if (orderCode === 0) {
        return;
      }
    }
    addressState.value.deliveryType = undefined;
    await getOrderInfo();
  }

  async function retrySettlement() {
    await settleWithDeliveryFallback();
  }

  onLoad(async (options) => {
    if (!options.data) {
      state.viewStatus = 'error';
      return;
    }
    try {
      state.orderPayload = JSON.parse(options.data);
    } catch (e) {
      state.viewStatus = 'error';
      return;
    }

    const { data, code } = await TradeConfigApi.getTradeConfig();
    if (code === 0) {
      addressState.value.isPickUp = data.deliveryPickUpEnabled;
    }
    await settleWithDeliveryFallback();
  });

  // 使用 watch 监听地址和配送方式的变化
  watch(addressState, async (newAddress, oldAddress) => {
    // 如果收货地址或配送方式有变化，则重新计算价格
    if (
      newAddress.addressInfo.id !== oldAddress.addressInfo.id ||
      newAddress.deliveryType !== oldAddress.deliveryType
    ) {
      await getOrderInfo();
    }
  });
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  /* Apple-inspired checkout skin; all overrides stay local to this page. */
  .checkout-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #86868b;
    --v2-text-inverse: #ffffff;
    --v2-brand-forest: #263b32;
    --v2-brand-olive: #263b32;
    --v2-brand-olive-dark: #263b32;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.055);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .checkout-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .order-card-box,
  .total-card-box,
  .bg-white.ss-p-20 {
    margin-left: 24rpx;
    margin-right: 24rpx;
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: var(--v2-radius-md);
    overflow: hidden;
  }

  .text-red,
  .total-num {
    color: var(--v2-accent-wine) !important;
    font-variant-numeric: tabular-nums;
  }

  :deep() {
    .uni-input-wrapper {
      width: 320rpx;
    }

    .uni-easyinput__content-input {
      font-size: 28rpx;
      height: 72rpx;
      text-align: right !important;
      padding-right: 0 !important;

      .uni-input-input {
        font-weight: 500;
        color: var(--v2-text-primary, #2e2a27);
        font-size: 26rpx;
        height: 32rpx;
        margin-top: 4rpx;
      }
    }

    .uni-easyinput__content {
      display: flex !important;
      align-items: center !important;
      justify-content: right !important;
    }
  }

  .score-img {
    width: 36rpx;
    height: 36rpx;
    margin: 0 4rpx;
  }

  .order-item.point-tip {
    height: auto;
    padding-bottom: 16rpx;
    justify-content: flex-start;
  }

  .order-item {
    height: 80rpx;

    .item-title {
      font-size: 28rpx;
      font-weight: 400;
    }
    .item-value {
      font-size: 28rpx;
      font-weight: 500;
      font-family: OPPOSANS;
    }

    .text-disabled {
      color: #bbbbbb;
    }

    .item-icon {
      color: var(--v2-text-muted, #786f66);
    }

    .remark-input {
      text-align: right;
    }

    .item-placeholder {
      color: var(--v2-text-muted, #786f66);
      font-size: 26rpx;
      text-align: right;
    }
  }

  .total-box-footer {
    height: 90rpx;

    .total-num {
      color: var(--v2-text-primary, #2e2a27);
      font-family: OPPOSANS;
    }
  }

  .footer-box {
    min-height: 112rpx;
    padding-bottom: env(safe-area-inset-bottom, 0px);
    background: var(--v2-bg-card);

    .submit-btn {
      width: 240rpx;
      min-height: 88rpx;
      border-radius: var(--v2-radius-pill);
      background: var(--v2-brand-olive);
      color: var(--v2-text-inverse);
      font-size: 28rpx;
      font-weight: 500;

      .goto-pay-text {
        line-height: 28rpx;
      }
    }

    .cancel-btn {
      width: 240rpx;
      height: 80rpx;
      font-size: 26rpx;
      background-color: #e5e5e5;
      color: var(--v2-text-muted, #786f66);
    }
  }

  .title {
    font-size: 36rpx;
    font-weight: 600;
    color: var(--v2-text-primary, #2e2a27);
  }

  .subtitle {
    font-size: 28rpx;
    color: var(--v2-text-muted, #786f66);
  }

  .cicon-checkbox {
    font-size: 36rpx;
    color: var(--ui-BG-Main);
  }

  .cicon-box {
    font-size: 36rpx;
    color: var(--v2-text-muted, #786f66);
  }

  .agree-box {
    padding-top: 16rpx;
    padding-bottom: 16rpx;
  }

  .agree-link {
    color: #16312b;
  }

  /* Delivery and address */
  .checkout-apple-page :deep(.allAddress) {
    width: 100%;
    padding: 24rpx 24rpx 14rpx !important;
    background: transparent;
    box-sizing: border-box;
  }

  .checkout-apple-page :deep(.allAddress .nav) {
    display: flex;
    width: 100%;
    margin: 0 0 14rpx;
    padding: 6rpx;
    border-radius: 999rpx;
    background: #e8e8ed;
    box-sizing: border-box;
  }

  .checkout-apple-page :deep(.allAddress .nav .item),
  .checkout-apple-page :deep(.allAddress .nav .item.on) {
    flex: 1;
    width: auto;
    height: 64rpx;
  }

  .checkout-apple-page :deep(.allAddress .nav .item.on::before),
  .checkout-apple-page :deep(.allAddress .nav .item.on2::before) {
    position: static;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 64rpx;
    border: 0;
    border-radius: 999rpx;
    background: transparent;
    color: #6e6e73;
    font-size: 26rpx;
    font-weight: 500;
    line-height: 1;
    box-sizing: border-box;
  }

  .checkout-apple-page :deep(.allAddress .nav .item.on::before) {
    background: #ffffff;
    box-shadow: 0 3rpx 12rpx rgba(0, 0, 0, 0.08);
    color: #1d1d1f;
    font-weight: 600;
  }

  .checkout-apple-page :deep(.allAddress .address) {
    width: 100%;
    max-height: none;
    min-height: 156rpx;
    margin: 0;
    padding: 28rpx;
    border: 0;
    border-radius: 28rpx !important;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .checkout-apple-page :deep(.allAddress .addressCon) {
    width: calc(100% - 52rpx);
    min-width: 0;
    color: #6e6e73;
    line-height: 1.55;
  }

  .checkout-apple-page :deep(.allAddress .addressCon .name) {
    color: #1d1d1f;
    font-size: 30rpx;
    font-weight: 600;
  }

  .checkout-apple-page :deep(.allAddress .addressCon .name .phone) {
    margin-left: 24rpx;
  }

  .checkout-apple-page :deep(.allAddress .addressCon .setaddress) {
    color: #1d1d1f;
    font-weight: 500;
  }

  .checkout-apple-page :deep(.allAddress .font-color) {
    color: #263b32 !important;
  }

  .checkout-apple-page :deep(.allAddress .line2) {
    width: 100%;
  }

  .checkout-apple-page :deep(.allAddress .line) {
    display: none;
  }

  /* Product, price and gift cards */
  .checkout-apple-page .order-card-box,
  .checkout-apple-page .total-card-box,
  .checkout-apple-page .bg-white.ss-p-20 {
    margin: 0 24rpx 20rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .checkout-apple-page .total-card-box,
  .checkout-apple-page .bg-white.ss-p-20 {
    padding: 20rpx 28rpx;
  }

  .checkout-apple-page :deep(.order-card-box .ss-order-card-warp) {
    margin-bottom: 0 !important;
    padding: 28rpx;
    background: #ffffff;
  }

  .checkout-apple-page :deep(.order-card-box .img-box) {
    border-radius: 20rpx;
    background: #f5f5f7;
  }

  .checkout-apple-page :deep(.order-card-box .title-text) {
    color: #1d1d1f;
    font-weight: 600;
    letter-spacing: 0;
  }

  .checkout-apple-page :deep(.order-card-box .spec-text),
  .checkout-apple-page :deep(.order-card-box .total-text) {
    color: #86868b;
  }

  .checkout-apple-page :deep(.order-card-box .price-text) {
    color: #1d1d1f !important;
  }

  .checkout-apple-page .order-card-box > .order-item {
    height: auto;
    min-height: 96rpx;
    padding: 0 28rpx;
    border-top: 1rpx solid #e8e8ed;
    border-radius: 0;
  }

  .checkout-apple-page .total-box-content.border-bottom {
    border-bottom-color: #e8e8ed;
  }

  .checkout-apple-page .order-item {
    height: auto;
    min-height: 88rpx;
    gap: 12rpx;
  }

  .checkout-apple-page .order-item .item-title {
    flex-shrink: 0;
    color: #1d1d1f;
  }

  .checkout-apple-page .order-item .item-value {
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
  }

  .checkout-apple-page .order-item .text-disabled {
    color: #86868b;
  }

  .checkout-apple-page .text-red {
    color: #263b32 !important;
  }

  .checkout-apple-page .total-num {
    color: #1d1d1f !important;
    font-family: var(--v2-font-sans);
    font-weight: 600;
  }

  .checkout-apple-page .total-card-box > .total-box-footer {
    height: 100rpx;
    margin-right: 0;
  }

  .checkout-apple-page .gift-tip {
    color: #6e6e73;
    line-height: 1.6;
  }

  .checkout-apple-page :deep(.uni-input-wrapper) {
    width: 42vw;
    max-width: 320rpx;
  }

  /* Adult confirmation */
  .checkout-apple-page :deep(.v2-checkout-guard) {
    margin: 0 24rpx 24rpx;
    padding: 28rpx;
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .checkout-apple-page :deep(.v2-checkout-guard .guard-title) {
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-weight: 600;
  }

  .checkout-apple-page :deep(.v2-checkout-guard .guard-checkbox) {
    border-color: #c7c7cc;
    border-radius: 50%;
  }

  .checkout-apple-page :deep(.v2-checkout-guard .guard-checkbox-checked) {
    border-color: #263b32;
    background: #263b32;
  }

  .checkout-apple-page :deep(.v2-checkout-guard .guard-text) {
    color: #6e6e73;
    line-height: 1.6;
  }

  .checkout-apple-page :deep(.v2-checkout-guard .guard-link) {
    color: #263b32;
  }

  /* Sticky order action */
  .checkout-apple-page .footer-box {
    min-height: 120rpx;
    padding-right: 24rpx;
    padding-left: 28rpx;
    border-top: 1rpx solid rgba(0, 0, 0, 0.06);
    background: rgba(255, 255, 255, 0.94);
    box-shadow: 0 -8rpx 28rpx rgba(0, 0, 0, 0.035);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .checkout-apple-page .footer-box .total-box-footer {
    height: auto;
  }

  .checkout-apple-page .footer-box .total-num {
    color: #1d1d1f !important;
    font-size: 38rpx;
    font-weight: 600;
  }

  .checkout-apple-page .footer-box .submit-btn {
    width: 240rpx;
    min-height: 88rpx;
    border-radius: 999rpx;
    background: #263b32;
    box-shadow: 0 6rpx 16rpx rgba(38, 59, 50, 0.16);
    color: #ffffff;
    font-weight: 600;
  }

  .checkout-apple-page .footer-box .submit-btn[disabled] {
    opacity: 0.45;
  }
</style>
