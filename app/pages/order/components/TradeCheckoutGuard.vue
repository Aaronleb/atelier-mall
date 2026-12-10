<template>
  <view class="v2-checkout-guard ss-p-24 ss-r-12 bg-white ss-m-y-16">
    <view class="guard-title ss-m-b-12">合规与交易确认</view>
    <label class="ss-flex ss-col-top" @tap="toggleAdultConfirm">
      <view class="guard-checkbox" :class="{ 'guard-checkbox-checked': adultConfirmed }">
        <text v-if="adultConfirmed" class="guard-checkbox-mark">✓</text>
      </view>
      <view class="guard-text ss-m-l-8">
        我已年满 18 周岁，确认本次购买的酒类商品仅供成年人饮用，并已阅读同意
        <text class="guard-link" @tap.stop="goDoc('/pages/public/agreement')">《用户协议》</text>
        与
        <text class="guard-link" @tap.stop="goDoc('/pages/public/privacy')">《隐私政策》</text>
      </view>
    </label>
    <view v-if="guardTip" class="guard-error ss-m-t-10">{{ guardTip }}</view>
  </view>
</template>

<script setup>
  /**
   * V2 结算页交易校验独立组件（供 Wave 2 挂载至 app/pages/order/confirm.vue）
   * 负责：1. 酒类成年确认勾选态；2. 客户端幂等请求键生成与重置；3. 提交前地址/库存/防连点校验
   */
  import { ref, watch } from 'vue';
  import sheep from '@/sheep';

  const props = defineProps({
    modelValue: {
      type: Boolean,
      default: false,
    },
    requireAdultConfirm: {
      type: Boolean,
      default: true,
    },
  });

  const emit = defineEmits(['update:modelValue', 'change']);

  const adultConfirmed = ref(Boolean(props.modelValue));
  const guardTip = ref('');
  const submitting = ref(false);
  const idempotentKey = ref(createIdemKey());

  watch(
    () => props.modelValue,
    (val) => {
      adultConfirmed.value = Boolean(val);
    },
  );

  function createIdemKey() {
    const rand = Math.random().toString(36).slice(2, 10);
    return `idem-${Date.now()}-${rand}`;
  }

  function toggleAdultConfirm() {
    adultConfirmed.value = !adultConfirmed.value;
    guardTip.value = '';
    emit('update:modelValue', adultConfirmed.value);
    emit('change', adultConfirmed.value);
  }

  function goDoc(url) {
    sheep.$router.go(url);
  }

  /**
   * 提交订单前执行交易前置校验，通过返回 { ok: true, idempotentKey, adultConfirmed }
   */
  function validateBeforeSubmit({ deliveryType, addressId, giftFlag, items = [] } = {}) {
    if (submitting.value) {
      guardTip.value = '订单提交中，请勿重复点击';
      return { ok: false, message: guardTip.value };
    }
    if (!Array.isArray(items) || items.length === 0) {
      guardTip.value = '暂无有效可结算商品';
      return { ok: false, message: guardTip.value };
    }
    if (deliveryType === 1 && !giftFlag && !addressId) {
      guardTip.value = '请先选择有效的收货地址';
      return { ok: false, message: guardTip.value };
    }
    if (props.requireAdultConfirm && !adultConfirmed.value) {
      guardTip.value = '含酒类商品须确认已年满18周岁并同意相关协议';
      // 结算页较长时，把合规确认区域滚动到可视区域，避免用户以为页面无法滚动/无法提交
      // #ifdef H5
      document
        .querySelector('.v2-checkout-guard')
        ?.scrollIntoView({ behavior: 'smooth', block: 'center' });
      // #endif
      // #ifndef H5
      uni.pageScrollTo({
        selector: '.v2-checkout-guard',
        duration: 300,
        fail: () => {},
      });
      // #endif
      return { ok: false, message: guardTip.value };
    }
    guardTip.value = '';
    submitting.value = true;
    return {
      ok: true,
      idempotentKey: idempotentKey.value,
      adultConfirmed: adultConfirmed.value,
    };
  }

  function releaseSubmitLock(resetIdemKey = false) {
    submitting.value = false;
    if (resetIdemKey) {
      idempotentKey.value = createIdemKey();
    }
  }

  defineExpose({
    validateBeforeSubmit,
    releaseSubmitLock,
    getIdempotentKey: () => idempotentKey.value,
  });
</script>

<style lang="scss" scoped>
  .v2-checkout-guard {
    border: 1rpx solid #efe9e0;
  }

  .guard-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #2b2623;
  }

  .guard-checkbox {
    width: 32rpx;
    height: 32rpx;
    flex-shrink: 0;
    margin-top: 2rpx;
    border: 2rpx solid #b9b1a6;
    border-radius: 6rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    box-sizing: border-box;
  }

  .guard-checkbox-checked {
    background: #6b2d3c;
    border-color: #6b2d3c;
  }

  .guard-checkbox-mark {
    color: #fff;
    font-size: 24rpx;
    line-height: 1;
  }

  .guard-text {
    font-size: 24rpx;
    line-height: 36rpx;
    color: #5a534c;
  }

  .guard-link {
    color: var(--v2-brand-olive-dark, #545a50);
  }

  .guard-error {
    font-size: 24rpx;
    color: #c43d3d;
  }
</style>
