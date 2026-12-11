<!-- 订单详情 -->
<template>
  <view class="v2-page order-detail-apple-page">
    <s-layout
      title="订单详情"
      class="index-wrap"
      navbar="inner"
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
    >
    <view
      class="state-box ss-flex-col ss-col-center ss-row-right"
      :style="[
        {
          marginTop: '-' + Number(statusBarHeight + 88) + 'rpx',
          paddingTop: Number(statusBarHeight + 88) + 'rpx',
        },
      ]"
    >
      <view class="ss-flex ss-m-t-32 ss-m-b-20">
        <!-- 待支付 -->
        <image
          v-if="state.orderInfo.status === 0"
          class="state-img"
          :src="sheep.$url.static('/static/img/shop/order/no_pay.png')"
        />
        <!-- 待发货 -->
        <image
          v-if="state.orderInfo.status === 10"
          class="state-img"
          :src="sheep.$url.static('/static/img/shop/order/order_loading.png')"
        />
        <!-- 已完成 -->
        <image
          v-else-if="state.orderInfo.status === 30"
          class="state-img"
          :src="sheep.$url.static('/static/img/shop/order/order_success.png')"
        />
        <!-- 已关闭 -->
        <image
          v-else-if="state.orderInfo.status === 40"
          class="state-img"
          :src="sheep.$url.static('/static/img/shop/order/order_close.png')"
        />
        <!-- 已发货 -->
        <image
          v-else-if="state.orderInfo.status === 20"
          class="state-img"
          :src="sheep.$url.static('/static/img/shop/order/order_express.png')"
        />
        <view class="ss-font-30">{{ formatOrderStatus(state.orderInfo) }}</view>
      </view>
      <view class="ss-font-26 ss-m-x-20 ss-m-b-70">
        {{ formatOrderStatusDescription(state.orderInfo) }}
      </view>
    </view>

    <!-- 收货地址 -->
    <view class="order-address-box" v-if="state.orderInfo.receiverAreaId > 0">
      <view class="ss-flex ss-col-center">
        <text class="address-username">
          {{ state.orderInfo.receiverName }}
        </text>
        <text class="address-phone">{{ state.orderInfo.receiverMobile }}</text>
      </view>
      <view class="address-detail">
        {{ state.orderInfo.receiverAreaName }} {{ state.orderInfo.receiverDetailAddress }}
      </view>
    </view>

    <!-- 礼赠（PRD A09） -->
    <view v-if="state.orderInfo.giftFlag && state.orderInfo.payStatus" class="gift-box">
      <view class="gift-head">
        <view>
          <view class="ss-font-28 font-bold">礼赠订单</view>
          <view class="ss-font-24 text-gray ss-m-t-4">
            {{ state.orderInfo.giftMessage || '一份心意，请查收' }}
          </view>
          <view class="ss-font-24 text-gray ss-m-t-4">
            {{
              state.orderInfo.giftClaimStatus === 0
                ? '等待好友填写收货地址'
                : '好友已填写地址，将尽快发货'
            }}
          </view>
        </view>
        <button class="ss-reset-button gift-share-btn" @tap="goGiftShare">送给好友</button>
      </view>
    </view>

    <!-- 修改收货地址（PRD A16，仅未发货的快递订单） -->
    <view
      v-if="state.orderInfo.status === 10 && state.orderInfo.deliveryType === 1"
      class="invoice-entry"
    >
      <view class="ss-font-24 text-gray">订单尚未发货，可修改收货地址</view>
      <button class="ss-reset-button invoice-btn" @tap="goChangeAddress">修改地址</button>
    </view>

    <!-- 发票（PRD A17） -->
    <view v-if="[10, 20, 30].includes(state.orderInfo.status)" class="invoice-entry">
      <view class="ss-font-24 text-gray">本单可开具电子发票</view>
      <button class="ss-reset-button invoice-btn" @tap="goInvoice">申请开票</button>
    </view>

    <view
      class="detail-goods"
      :style="[{ marginTop: state.orderInfo.receiverAreaId > 0 ? '0' : '-40rpx' }]"
    >
      <!-- 订单信 -->
      <view class="order-list" v-for="item in state.orderInfo.items" :key="item.goods_id">
        <view class="order-card">
          <s-goods-item
            @tap="onGoodsDetail(item.spuId)"
            :img="item.picUrl"
            :title="item.spuName"
            :skuText="item.properties.map((property) => property.valueName).join(' ')"
            :price="item.price"
            :num="item.count"
          >
            <template #tool>
              <view class="ss-flex">
                <button
                  class="ss-reset-button apply-btn"
                  v-if="[10, 20, 30].includes(state.orderInfo.status) && item.afterSaleStatus === 0"
                  @tap.stop="
                    sheep.$router.go('/pages/order/aftersale/apply', {
                      orderId: state.orderInfo.id,
                      itemId: item.id,
                    })
                  "
                >
                  申请售后
                </button>
                <button
                  class="ss-reset-button apply-btn"
                  v-if="item.afterSaleStatus === 10"
                  @tap.stop="
                    sheep.$router.go('/pages/order/aftersale/detail', {
                      id: item.afterSaleId,
                    })
                  "
                >
                  退款中
                </button>
                <button
                  class="ss-reset-button apply-btn"
                  v-if="item.afterSaleStatus === 20"
                  @tap.stop="
                    sheep.$router.go('/pages/order/aftersale/detail', {
                      id: item.afterSaleId,
                    })
                  "
                >
                  退款成功
                </button>
              </view>
            </template>
            <template #priceSuffix>
              <button class="ss-reset-button tag-btn" v-if="item.status_text">
                {{ item.status_text }}
              </button>
            </template>
          </s-goods-item>
        </view>
      </view>
    </view>

    <!--  自提核销  -->
    <PickUpVerify
      :order-info="state.orderInfo"
      :systemStore="systemStore"
      ref="pickUpVerifyRef"
    ></PickUpVerify>

    <!-- 订单信息 -->
    <view class="notice-box">
      <view class="notice-box__content">
        <view class="notice-item--center">
          <view class="ss-flex ss-flex-1">
            <text class="title">订单编号：</text>
            <text class="detail">{{ state.orderInfo.no }}</text>
          </view>
          <button class="ss-reset-button copy-btn" @tap="onCopy">复制</button>
        </view>
        <view class="notice-item">
          <text class="title">下单时间：</text>
          <text class="detail">
            {{ sheep.$helper.timeFormat(state.orderInfo.createTime, 'yyyy-mm-dd hh:MM:ss') }}
          </text>
        </view>
        <view class="notice-item" v-if="state.orderInfo.payTime">
          <text class="title">支付时间：</text>
          <text class="detail">
            {{ sheep.$helper.timeFormat(state.orderInfo.payTime, 'yyyy-mm-dd hh:MM:ss') }}
          </text>
        </view>
        <view class="notice-item">
          <text class="title">支付方式：</text>
          <text class="detail">{{ state.orderInfo.payChannelName || '-' }}</text>
        </view>
      </view>
    </view>

    <!-- 价格信息 -->
    <view class="order-price-box">
      <view class="notice-item ss-flex ss-row-between">
        <text class="title">商品总额</text>
        <view class="ss-flex">
          <text class="detail">￥{{ fen2yuan(state.orderInfo.totalPrice) }}</text>
        </view>
      </view>
      <view class="notice-item ss-flex ss-row-between">
        <text class="title">运费</text>
        <text class="detail">￥{{ fen2yuan(state.orderInfo.deliveryPrice) }}</text>
      </view>
      <view class="notice-item ss-flex ss-row-between" v-if="state.orderInfo.couponPrice > 0">
        <text class="title">优惠劵金额</text>
        <text class="detail">-¥{{ fen2yuan(state.orderInfo.couponPrice) }}</text>
      </view>
      <view class="notice-item ss-flex ss-row-between" v-if="state.orderInfo.pointPrice > 0">
        <text class="title">积分抵扣</text>
        <text class="detail">-¥{{ fen2yuan(state.orderInfo.pointPrice) }}</text>
      </view>
      <view class="notice-item ss-flex ss-row-between" v-if="state.orderInfo.discountPrice > 0">
        <text class="title">活动优惠</text>
        <text class="detail">¥{{ fen2yuan(state.orderInfo.discountPrice) }}</text>
      </view>
      <view class="notice-item ss-flex ss-row-between" v-if="state.orderInfo.vipPrice > 0">
        <text class="title">会员优惠</text>
        <text class="detail">-¥{{ fen2yuan(state.orderInfo.vipPrice) }}</text>
      </view>
      <view class="notice-item all-rpice-item ss-flex ss-m-t-20">
        <text class="title">{{ state.orderInfo.payStatus ? '已付款' : '需付款' }}</text>
        <text class="detail all-price">￥{{ fen2yuan(state.orderInfo.payPrice) }}</text>
      </view>
      <view
        class="notice-item all-rpice-item ss-flex ss-m-t-20"
        v-if="state.orderInfo.refundPrice > 0"
      >
        <text class="title">已退款</text>
        <text class="detail all-price">￥{{ fen2yuan(state.orderInfo.refundPrice) }}</text>
      </view>
    </view>

    <!-- 底部按钮 -->
    <!-- TODO: 查看物流、等待成团、评价完后返回页面没刷新页面 -->
    <su-fixed bottom placeholder bg="bg-white" v-if="state.orderInfo.buttons?.length">
      <view class="footer-box ss-flex ss-col-center ss-row-right">
        <button
          class="ss-reset-button cancel-btn"
          v-if="state.orderInfo.buttons?.includes('cancel')"
          @tap="onCancel(state.orderInfo.id)"
        >
          取消订单
        </button>
        <button
          class="ss-reset-button pay-btn ui-BG-Main-Gradient"
          v-if="state.orderInfo.buttons?.includes('pay')"
          @tap="onPay(state.orderInfo.payOrderId)"
        >
          继续支付
        </button>
        <button
          class="ss-reset-button cancel-btn"
          v-if="state.orderInfo.buttons?.includes('combination')"
          @tap="
            sheep.$router.go('/pages/activity/groupon/detail', {
              id: state.orderInfo.combinationRecordId,
            })
          "
        >
          拼团详情
        </button>
        <button
          class="ss-reset-button cancel-btn"
          v-if="state.orderInfo.buttons?.includes('express')"
          @tap="onExpress(state.orderInfo.id)"
        >
          查看物流
        </button>
        <button
          class="ss-reset-button cancel-btn"
          v-if="state.orderInfo.buttons?.includes('confirm')"
          @tap="onConfirm(state.orderInfo.id)"
        >
          确认收货
        </button>
        <button
          class="ss-reset-button cancel-btn"
          v-if="state.orderInfo.buttons?.includes('comment')"
          @tap="onComment(state.orderInfo.id)"
        >
          评价
        </button>
      </view>
    </su-fixed>
    </s-layout>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { onLoad, onShow, onUnload } from '@dcloudio/uni-app';
  import { reactive, ref, watch } from 'vue';
  import { isEmpty } from '@/sheep/helper/lodash';
  import {
    fen2yuan,
    formatOrderStatus,
    formatOrderStatusDescription,
    handleOrderButtons,
  } from '@/sheep/hooks/useGoods';
  import OrderApi from '@/sheep/api/trade/order';
  import DeliveryApi from '@/sheep/api/trade/delivery';
  import PayOrderApi from '@/sheep/api/pay/order';
  import PickUpVerify from '@/pages/order/pickUpVerify.vue';

  const statusBarHeight = sheep.$platform.device.statusBarHeight * 2;
  const headerBg = sheep.$url.css('/static/img/shop/order/order_bg.png');

  const state = reactive({
    orderInfo: {},
  });

  // ========== 门店自提（核销） ==========
  const systemStore = ref({}); // 门店信息

  // 复制
  const onCopy = () => {
    sheep.$helper.copyText(state.orderInfo.no);
  };

  // 去支付
  function onPay(payOrderId) {
    sheep.$router.go('/pages/pay/index', {
      id: payOrderId,
    });
  }

  // 查看商品
  function onGoodsDetail(id) {
    sheep.$router.go('/pages/goods/index', {
      id,
    });
  }

  // 取消订单
  async function onCancel(orderId) {
    uni.showModal({
      title: '提示',
      content: '确定要取消订单吗?',
      success: async function (res) {
        if (!res.confirm) {
          return;
        }
        const { code } = await OrderApi.cancelOrder(orderId);
        if (code === 0) {
          await getOrderDetail(orderId);
        }
      },
    });
  }

  // 查看物流
  async function onExpress(id) {
    sheep.$router.go('/pages/order/express/log', {
      id,
    });
  }

  // 确认收货
  async function onConfirm(orderId, ignore = false) {
    // 需开启确认收货组件
    // todo: 芋艿：【微信物流】待接入微信 https://gitee.com/sheepjs/shopro-uniapp/commit/a6bbba49b84dd418b84c5fefc8b7463df8f4901f
    // 1.怎么检测是否开启了发货组件功能？如果没有开启的话就不能在这里return出去
    // 2.如果开启了走mpConfirm方法,需要在App.vue的show方法中拿到确认收货结果
    let isOpenBusinessView = true;
    if (
      sheep.$platform.name === 'WechatMiniProgram' &&
      !isEmpty(state.orderInfo.wechat_extra_data) &&
      isOpenBusinessView &&
      !ignore
    ) {
      mpConfirm(orderId);
      return;
    }

    uni.showModal({
      title: '提示',
      content: '确认收货吗？',
      success: async function (res) {
        if (!res.confirm) {
          return;
        }
        // 正常的确认收货流程
        const { code } = await OrderApi.receiveOrder(orderId);
        if (code === 0) {
          await getOrderDetail(orderId);
        }
      },
    });
  }

  // #ifdef MP-WEIXIN
  // 小程序确认收货组件
  function mpConfirm(orderId) {
    if (!wx.openBusinessView) {
      sheep.$helper.toast(`请升级微信版本`);
      return;
    }
    wx.openBusinessView({
      businessType: 'weappOrderConfirm',
      extraData: {
        merchant_trade_no: state.orderInfo.wechat_extra_data.merchant_trade_no,
        transaction_id: state.orderInfo.wechat_extra_data.transaction_id,
      },
      success(response) {
        console.log('success:', response);
        if (response.errMsg === 'openBusinessView:ok') {
          if (response.extraData.status === 'success') {
            onConfirm(orderId, true);
          }
        }
      },
      fail(error) {
        console.log('error:', error);
      },
      complete(result) {
        console.log('result:', result);
      },
    });
  }

  // #endif

  // 评价
  function onComment(id) {
    sheep.$router.go('/pages/goods/comment/add', {
      id,
    });
  }

  const pickUpVerifyRef = ref();

  async function getOrderDetail(id) {
    // 对详情数据进行适配
    let res;
    if (state.comeinType === 'wechat') {
      // TODO 芋艿：【微信物流】微信场景下
      res = await OrderApi.getOrderDetail(id, {
        merchant_trade_no: state.merchantTradeNo,
      });
    } else {
      res = await OrderApi.getOrderDetail(id);
    }
    if (res.code === 0) {
      state.orderInfo = res.data;
      handleOrderButtons(state.orderInfo);
      // 配送方式：门店自提
      if (res.data.pickUpStoreId) {
        const { data } = await DeliveryApi.getDeliveryPickUpStore(res.data.pickUpStoreId);
        systemStore.value = data || {};
      }
      if (state.orderInfo.deliveryType === 2 && state.orderInfo.payStatus) {
        pickUpVerifyRef.value && pickUpVerifyRef.value.markCode(res.data.pickUpVerifyCode);
      }
    } else {
      sheep.$router.back();
    }
  }

  onShow(async () => {
    // onShow 中获取订单列表,保证跳转后页面为最新状态
    // 有几率在 onLoad 完成 state.orderInfo.id 赋值前进入 onShow
    if (state.orderInfo.id) {
      await getOrderDetail(state.orderInfo.id);
    }
  });

  onLoad(async (options) => {
    let id = 0;
    if (options.id) {
      id = options.id;
    }
    // 场景：例如说“微信小程序购物订单”
    // https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/order_center/order_center.html
    // （小程序商品订单详情 path）配置参考：pages/order/detail?payOrderNo=${商品订单号} 。其中：${商品订单号} out_trade_no 为 payOrderNo
    if (!id && options.payOrderNo) {
      // 查询支付订单：根据 payOrderNo 取 merchantOrderId ，merchantOrderId 即 tradeOrderId
      const payOrder = await PayOrderApi.getOrder(undefined, undefined, options.payOrderNo);
      if (payOrder.code === 0) {
        id = payOrder.data?.merchantOrderId;
      }
    }
    state.orderInfo.id = id;
    // 完成 state.orderInfo.id 赋值后加载一次detail，但有几率与 onShow 重复可能导致 detail 会加载两次。
    await getOrderDetail(state.orderInfo.id);
    // 监听地址列表选择（PRD A16 修改收货地址）
    uni.$on('SELECT_ADDRESS', onSelectAddress);
  });

  onUnload(() => {
    uni.$off('SELECT_ADDRESS', onSelectAddress);
  });

  // 修改收货地址：跳转地址列表选择
  function goChangeAddress() {
    sheep.$router.go('/pages/user/address/list', { type: 'select' });
  }

  // 监听地址选择事件
  function onSelectAddress(payload) {
    const address = payload?.addressInfo;
    if (!address?.id) {
      return;
    }
    OrderApi.updateOrderAddress({
      orderId: state.orderInfo.id,
      addressId: address.id,
    }).then((res) => {
      if (res.code === 0) {
        sheep.$helper.toast('地址修改成功');
        getOrderDetail(state.orderInfo.id);
      } else {
        sheep.$helper.toast(res.msg || '地址修改失败');
      }
    });
  }

  // 申请开票
  function goInvoice() {
    sheep.$router.go('/pages/user/invoice/apply', {
      orderId: state.orderInfo.id,
      amount: state.orderInfo.payPrice,
    });
  }

  // 礼赠：分享给好友
  function goGiftShare() {
    sheep.$router.go('/pages/gift/share', { orderId: state.orderInfo.id });
  }
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  /* Apple-inspired order detail skin; all overrides stay local to this page. */
  .order-detail-apple-page {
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
    --v2-border-subtle: rgba(0, 0, 0, 0.055);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .order-detail-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .score-img {
    width: 36rpx;
    height: 36rpx;
    margin: 0 4rpx;
  }

  .apply-btn {
    width: 140rpx;
    height: 50rpx;
    border-radius: 25rpx;
    font-size: 24rpx;
    border: 2rpx solid #dcdcdc;
    line-height: normal;
    margin-left: 16rpx;
  }

  .state-box {
    color: rgba(#fff, 0.9);
    width: 100%;
    background: v-bind(headerBg) no-repeat,
      linear-gradient(90deg, var(--ui-BG-Main), var(--ui-BG-Main-gradient));
    background-size: 750rpx 100%;
    box-sizing: border-box;

    .state-img {
      width: 60rpx;
      height: 60rpx;
      margin-right: 20rpx;
    }
  }

  .order-address-box {
    background-color: #fff;
    border-radius: 10rpx;
    margin: -50rpx 20rpx 16rpx 20rpx;
    padding: 44rpx 34rpx 42rpx 20rpx;
    font-size: 30rpx;
    box-sizing: border-box;
    font-weight: 500;
    color: rgba(51, 51, 51, 1);

    .address-username {
      margin-right: 20rpx;
    }

    .address-detail {
      font-size: 26rpx;
      font-weight: 500;
      color: rgba(153, 153, 153, 1);
      margin-top: 20rpx;
    }
  }

  .detail-goods {
    border-radius: 10rpx;
    margin: 0 20rpx 20rpx 20rpx;

    .order-list {
      margin-bottom: 20rpx;
      background-color: #fff;

      .order-card {
        padding: 20rpx 0;

        .order-sku {
          font-size: 24rpx;

          font-weight: 400;
          color: rgba(153, 153, 153, 1);
          width: 450rpx;
          margin-bottom: 20rpx;

          .order-num {
            margin-right: 10rpx;
          }
        }

        .tag-btn {
          margin-left: 16rpx;
          font-size: 24rpx;
          height: 36rpx;
          color: var(--ui-BG-Main);
          border: 2rpx solid var(--ui-BG-Main);
          border-radius: 14rpx;
          padding: 0 4rpx;
        }
      }
    }
  }

  // 订单信息。
  .notice-box {
    background: #fff;
    border-radius: 10rpx;
    margin: 0 20rpx 20rpx 20rpx;

    .notice-box__head {
      font-size: 30rpx;

      font-weight: 500;
      color: rgba(51, 51, 51, 1);
      line-height: 80rpx;
      border-bottom: 1rpx solid #dfdfdf;
      padding: 0 25rpx;
    }

    .notice-box__content {
      padding: 20rpx;

      .self-pickup-box {
        width: 100%;

        .self-pickup--img {
          width: 200rpx;
          height: 200rpx;
          margin: 40rpx 0;
        }
      }
    }

    .notice-item,
    .notice-item--center {
      display: flex;
      align-items: center;
      line-height: normal;
      margin-bottom: 24rpx;

      .title {
        font-size: 28rpx;
        color: var(--v2-text-muted, #786f66);
      }

      .detail {
        font-size: 28rpx;
        color: var(--v2-text-primary, #2e2a27);
        flex: 1;
      }
    }
  }

  .copy-btn {
    width: 100rpx;
    line-height: 50rpx;
    border-radius: 25rpx;
    padding: 0;
    background: rgba(238, 238, 238, 1);
    font-size: 22rpx;
    font-weight: 400;
    color: rgba(51, 51, 51, 1);
  }

  // 订单价格信息
  .order-price-box {
    background-color: #fff;
    border-radius: 10rpx;
    padding: 20rpx;
    margin: 0 20rpx 20rpx 20rpx;

    .notice-item {
      line-height: 70rpx;

      .title {
        font-size: 28rpx;
        color: var(--v2-text-muted, #786f66);
      }

      .detail {
        font-size: 28rpx;
        color: var(--v2-text-primary, #2e2a27);
        font-family: OPPOSANS;
      }
    }

    .all-rpice-item {
      justify-content: flex-end;
      align-items: center;

      .title {
        font-size: 26rpx;
        font-weight: 500;
        color: var(--v2-text-primary, #2e2a27);
        line-height: normal;
      }

      .all-price {
        font-size: 26rpx;
        font-family: OPPOSANS;
        line-height: normal;
        color: $red;
      }
    }
  }

  // 底部
  .footer-box {
    height: 100rpx;
    width: 100%;
    box-sizing: border-box;
    border-radius: 10rpx;
    padding-right: 20rpx;

    .cancel-btn {
      width: 160rpx;
      height: 60rpx;
      background: #eeeeee;
      border-radius: 30rpx;
      margin-right: 20rpx;
      font-size: 26rpx;
      font-weight: 400;
      color: var(--v2-text-primary, #2e2a27);
    }

    .pay-btn {
      width: 160rpx;
      height: 60rpx;
      font-size: 26rpx;
      border-radius: 30rpx;
      font-weight: 500;
      color: #fff;
    }
  }

  .gift-box {
    margin: 0 20rpx 24rpx;
    padding: 24rpx;
    border-radius: 16rpx;
    background: #16312b;
    color: #f7f4ee;

    .gift-head {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }

    .text-gray {
      color: rgba(247, 244, 238, 0.7) !important;
    }

    .gift-share-btn {
      height: 64rpx;
      line-height: 64rpx;
      padding: 0 28rpx;
      border-radius: 32rpx;
      background: #c9a227;
      color: #16312b;
      font-size: 26rpx;
    }
  }

  .invoice-entry {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin: 0 20rpx 24rpx;
    padding: 20rpx 24rpx;
    border-radius: 16rpx;
    background: #fff;

    .invoice-btn {
      height: 60rpx;
      line-height: 60rpx;
      padding: 0 28rpx;
      border-radius: 30rpx;
      background: #f1ede4;
      color: #16312b;
      font-size: 24rpx;
    }
  }

  /* Quiet status header and floating navigation */
  .order-detail-apple-page .state-box {
    background: #f5f5f7 !important;
    color: #1d1d1f;
  }

  .order-detail-apple-page .state-box .state-img {
    display: none;
  }

  .order-detail-apple-page .state-box .ss-font-30 {
    font-size: 34rpx;
    font-weight: 600;
  }

  .order-detail-apple-page .state-box .ss-font-26 {
    color: #6e6e73;
    line-height: 1.5;
    text-align: center;
  }

  .order-detail-apple-page :deep(.ui-navbar-box .ui-bar) {
    color: #1d1d1f !important;
  }

  .order-detail-apple-page :deep(.ui-navbar-box .icon-box) {
    border: 1rpx solid rgba(0, 0, 0, 0.05);
    background: rgba(255, 255, 255, 0.9);
    box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  /* Address, goods and service cards */
  .order-detail-apple-page .order-address-box {
    margin: -50rpx 24rpx 20rpx;
    padding: 32rpx 28rpx;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
    color: #1d1d1f;
  }

  .order-detail-apple-page .address-username {
    margin-right: 20rpx;
    font-weight: 600;
  }

  .order-detail-apple-page .address-detail {
    margin-top: 16rpx;
    color: #6e6e73;
    font-size: 26rpx;
    font-weight: 400;
    line-height: 1.55;
  }

  .order-detail-apple-page .detail-goods {
    margin-right: 24rpx;
    margin-left: 24rpx;
  }

  .order-detail-apple-page .detail-goods .order-list {
    margin-bottom: 20rpx;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
    overflow: hidden;
  }

  .order-detail-apple-page .detail-goods .order-card {
    padding: 0;
  }

  .order-detail-apple-page :deep(.detail-goods .ss-order-card-warp) {
    padding: 28rpx;
    background: #ffffff;
  }

  .order-detail-apple-page :deep(.detail-goods .img-box) {
    border-radius: 20rpx;
    background: #f5f5f7;
  }

  .order-detail-apple-page :deep(.detail-goods .title-text) {
    color: #1d1d1f;
    font-weight: 600;
    letter-spacing: 0;
  }

  .order-detail-apple-page :deep(.detail-goods .spec-text),
  .order-detail-apple-page :deep(.detail-goods .total-text) {
    color: #86868b;
  }

  .order-detail-apple-page :deep(.detail-goods .price-text) {
    color: #1d1d1f !important;
  }

  .order-detail-apple-page .apply-btn {
    min-width: 140rpx;
    min-height: 64rpx;
    height: auto;
    padding: 0 22rpx;
    border: 0;
    border-radius: 999rpx;
    background: #f5f5f7;
    color: #263b32;
    font-size: 24rpx;
  }

  .order-detail-apple-page .detail-goods .tag-btn {
    border-color: #263b32;
    color: #263b32;
  }

  .order-detail-apple-page .gift-box,
  .order-detail-apple-page .invoice-entry {
    margin: 0 24rpx 20rpx;
    padding: 24rpx 28rpx;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
    color: #1d1d1f;
  }

  .order-detail-apple-page .gift-box .text-gray,
  .order-detail-apple-page .invoice-entry .text-gray {
    color: #6e6e73 !important;
    line-height: 1.55;
  }

  .order-detail-apple-page .gift-share-btn {
    flex-shrink: 0;
    margin-left: 20rpx;
    border-radius: 999rpx;
    background: #263b32;
    color: #ffffff;
  }

  .order-detail-apple-page .invoice-btn {
    flex-shrink: 0;
    margin-left: 20rpx;
    border-radius: 999rpx;
    background: #f5f5f7;
    color: #263b32;
  }

  /* Order metadata and amount */
  .order-detail-apple-page .notice-box,
  .order-detail-apple-page .order-price-box {
    margin: 0 24rpx 20rpx;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .order-detail-apple-page .notice-box__content {
    padding: 28rpx;
  }

  .order-detail-apple-page .notice-box .notice-item,
  .order-detail-apple-page .notice-box .notice-item--center {
    min-height: 64rpx;
    margin-bottom: 0;
  }

  .order-detail-apple-page .notice-box .title,
  .order-detail-apple-page .order-price-box .title {
    flex-shrink: 0;
    color: #6e6e73;
  }

  .order-detail-apple-page .notice-box .detail,
  .order-detail-apple-page .order-price-box .detail {
    min-width: 0;
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    overflow-wrap: anywhere;
  }

  .order-detail-apple-page .notice-item--center .ss-flex-1 {
    min-width: 0;
  }

  .order-detail-apple-page .copy-btn {
    flex-shrink: 0;
    width: 96rpx;
    margin-left: 16rpx;
    border-radius: 999rpx;
    background: #f5f5f7;
    color: #263b32;
  }

  .order-detail-apple-page .order-price-box {
    padding: 20rpx 28rpx;
  }

  .order-detail-apple-page .order-price-box .notice-item {
    min-height: 72rpx;
  }

  .order-detail-apple-page .order-price-box .all-rpice-item {
    margin-top: 16rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid #e8e8ed;
  }

  .order-detail-apple-page .order-price-box .all-rpice-item .all-price {
    margin-left: 16rpx;
    color: #1d1d1f;
    font-size: 34rpx;
    font-weight: 600;
  }

  /* Sticky order actions */
  .order-detail-apple-page .footer-box {
    min-height: 112rpx;
    height: auto;
    padding: 12rpx 24rpx;
    border-top: 1rpx solid rgba(0, 0, 0, 0.06);
    border-radius: 0;
    background: rgba(255, 255, 255, 0.94);
    box-shadow: 0 -8rpx 28rpx rgba(0, 0, 0, 0.035);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .order-detail-apple-page .footer-box .cancel-btn,
  .order-detail-apple-page .footer-box .pay-btn {
    min-height: 80rpx;
    height: auto;
    padding: 0 28rpx;
    border-radius: 999rpx;
    font-weight: 500;
  }

  .order-detail-apple-page .footer-box .cancel-btn {
    margin-right: 16rpx;
    background: #f5f5f7;
    color: #1d1d1f;
  }

  .order-detail-apple-page .footer-box .pay-btn {
    background: #263b32 !important;
    box-shadow: 0 6rpx 16rpx rgba(38, 59, 50, 0.16);
    color: #ffffff;
  }
</style>