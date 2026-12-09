<template>
  <s-layout :bgStyle="{ color: '#fff' }" tabbar="/pages/index/cart" title="购物车">
    <s-empty
      v-if="state.list.length === 0"
      icon="/static/cart-empty.png"
      text="购物车空空如也,快去逛逛吧~"
      showAction
      actionText="去逛逛"
      actionUrl="/pages/goods/list"
    />

    <!-- 头部 -->
    <view v-if="state.list.length" class="cart-box ss-flex ss-flex-col ss-row-between">
      <view class="cart-header ss-flex ss-col-center ss-row-between ss-p-x-30">
        <view class="header-left ss-flex ss-col-center ss-font-26">
          共
          <text class="goods-number ui-TC-Main ss-flex">{{ state.list.length }}</text>
          件商品
        </view>
        <view class="header-right">
          <button v-if="state.editMode" class="ss-reset-button" @tap="onChangeEditMode(false)">
            取消
          </button>
          <button v-else class="ss-reset-button ui-TC-Main" @tap="onChangeEditMode(true)">
            编辑
          </button>
        </view>
      </view>
      <!-- 内容 -->
      <view class="cart-content ss-flex-1 ss-p-x-30 ss-m-b-40">
        <view v-for="item in state.list" :key="item.id" class="goods-box ss-r-10 ss-m-b-14">
          <view class="ss-flex ss-col-center">
            <label class="check-box ss-flex ss-col-center ss-p-l-10" @tap="onSelectSingle(item.id)">
              <radio
                :checked="state.selectedIds.includes(item.id)"
                color="var(--ui-BG-Main)"
                style="transform: scale(0.8)"
                @tap.stop="onSelectSingle(item.id)"
              />
            </label>
            <view v-if="isItemInvalid(item) && !state.editMode" class="down-box">
              {{ getItemInvalidText(item) }}
            </view>
            <s-goods-item
              :img="item.spu.picUrl || item.goods.image"
              :price="item.sku.price"
              :skuText="
                !item.sku.properties || item.sku.properties.length === 0
                  ? '默认规格'
                  : item.sku.properties.length > 1
                    ? item.sku.properties.map((p) => p.valueName).join(' ')
                    : item.sku.properties[0].valueName
              "
              :title="item.spu.name"
              :titleWidth="400"
              priceColor="#FF3000"
            >
              <template v-if="!state.editMode" v-slot:tool>
                <su-number-box
                  v-model="item.count"
                  :max="item.sku.stock"
                  :min="0"
                  :step="1"
                  @change="onNumberChange($event, item)"
                />
              </template>
            </s-goods-item>
            <view v-if="!state.editMode" class="sku-edit-row">
              <button class="ss-reset-button sku-edit-btn" @tap="openSkuEditor(item)">
                修改规格
              </button>
            </view>
          </view>
        </view>
      </view>
      <!-- 底部 -->
      <su-fixed v-if="state.list.length > 0" :isInset="false" :val="48" bottom placeholder>
        <view class="cart-footer ss-flex ss-col-center ss-row-between ss-p-x-30 border-bottom">
          <view class="footer-left ss-flex ss-col-center">
            <label class="check-box ss-flex ss-col-center ss-p-r-30" @tap="onSelectAll">
              <radio
                :checked="state.isAllSelected"
                color="var(--ui-BG-Main)"
                style="transform: scale(0.8)"
                @tap.stop="onSelectAll"
              />
              <view class="ss-m-l-8"> 全选</view>
            </label>
            <text>合计：</text>
            <view class="text-price price-text">
              {{ fen2yuan(state.totalPriceSelected) }}
            </view>
          </view>
          <view class="footer-right">
            <button
              v-if="state.editMode"
              class="ss-reset-button ui-BG-Main-Gradient pay-btn ui-Shadow-Main"
              @tap="onDelete"
            >
              删除
            </button>
            <button
              v-else
              class="ss-reset-button ui-BG-Main-Gradient pay-btn ui-Shadow-Main"
              @tap="onConfirm"
            >
              去结算
              {{ state.selectedIds?.length ? `(${state.selectedIds.length})` : '' }}
            </button>
          </view>
        </view>
      </su-fixed>
    </view>

    <!-- 修改规格 -->
    <su-popup
      :show="state.skuEditor.show"
      round="16"
      :showClose="true"
      @close="state.skuEditor.show = false"
    >
      <view class="sku-editor">
        <view class="sku-editor-title">选择规格</view>
        <view v-if="state.skuEditor.loading" class="sku-editor-empty">加载中...</view>
        <view v-else-if="!state.skuEditor.skus.length" class="sku-editor-empty">
          暂无可选规格
        </view>
        <scroll-view v-else scroll-y class="sku-editor-list">
          <view
            v-for="sku in state.skuEditor.skus"
            :key="sku.id"
            class="sku-option"
            :class="{
              'sku-option-active': state.skuEditor.selectedId === sku.id,
              'sku-option-disabled': Number(sku.stock || 0) <= 0,
            }"
            @tap="chooseSku(sku)"
          >
            <view class="sku-option-name">
              {{ sku.properties?.length ? sku.properties.map((p) => p.valueName).join(' ') : '默认规格' }}
            </view>
            <view class="sku-option-meta">
              <text>￥{{ fen2yuan(sku.price) }}</text>
              <text>{{ Number(sku.stock || 0) > 0 ? `库存 ${sku.stock}` : '已售罄' }}</text>
            </view>
          </view>
        </scroll-view>
      </view>
    </su-popup>
  </s-layout>
</template>

<script setup>
  import sheep from '@/sheep';
  import { onShow } from '@dcloudio/uni-app';
  import SpuApi from '@/sheep/api/product/spu';
  import { computed, reactive } from 'vue';
  import { fen2yuan } from '@/sheep/hooks/useGoods';
  import { isEmpty } from '@/sheep/helper/utils';

  // 隐藏原生tabBar
  uni.hideTabBar({
    fail: () => {},
  });

  const sys_navBar = sheep.$platform.navbar;
  const cart = sheep.$store('cart');

  const state = reactive({
    editMode: computed(() => cart.editMode),
    list: computed(() => cart.list),
    selectedList: [],
    selectedIds: computed(() => cart.selectedIds),
    isAllSelected: computed(() => cart.isAllSelected),
    totalPriceSelected: computed(() => cart.totalPriceSelected),
    skuEditor: {
      show: false,
      loading: false,
      item: null,
      skus: [],
      selectedId: null,
    },
  });

  // V2：失效/下架/库存不足独立判定，不阻塞其他有效商品结算
  function isItemInvalid(item) {
    if (!item || !item.spu || !item.sku) return true;
    return item.spu.status !== 1 || Number(item.spu.stock || 0) <= 0 || Number(item.sku.stock || 0) <= 0;
  }

  function getItemInvalidText(item) {
    if (item?.invalidReason) return item.invalidReason;
    if (!item?.spu || item.spu.status !== 1) return '该商品已下架';
    if (!item?.sku || Number(item.sku.stock || 0) <= 0 || Number(item.spu.stock || 0) <= 0) return '该商品已售罄';
    if (item.stockEnough === false || item.count > item.sku.stock) {
      return `库存不足，最多可购 ${item.sku.stock} 件`;
    }
    return '';
  }

  // 单选选中
  function onSelectSingle(id) {
    const target = state.list.find((item) => item.id === id);
    if (!state.editMode && isItemInvalid(target)) {
      sheep.$helper.toast(getItemInvalidText(target) || '该商品暂不可结算');
      return;
    }
    cart.selectSingle(id);
  }

  // 编辑、取消
  function onChangeEditMode(flag) {
    cart.onChangeEditMode(flag);
  }

  // 全选
  function onSelectAll() {
    cart.selectAll(!state.isAllSelected);
  }

  // 结算（自动过滤失效项，避免失效商品阻塞有效商品结算）
  async function onConfirm() {
    const items = [];
    const selectedRaw = state.list.filter((item) => state.selectedIds.includes(item.id));
    const validSelected = selectedRaw.filter((item) => !isItemInvalid(item));
    const stockExceeded = validSelected.find((item) => item.count > Number(item.sku?.stock || 0));
    if (stockExceeded) {
      sheep.$helper.toast(`【${stockExceeded.spu?.name || '商品'}】库存不足，最多可购 ${stockExceeded.sku?.stock || 0} 件`);
      return;
    }
    state.selectedList = validSelected;
    state.selectedList.map((item) => {
      items.push({
        skuId: item.sku.id,
        count: item.count,
        cartId: item.id,
        categoryId: item.spu.categoryId,
      });
    });
    if (isEmpty(items)) {
      sheep.$helper.toast('请先选择有效商品');
      return;
    }
    await validateDeliveryType(state.selectedList.map((item) => item.spu).map((spu) => spu.id));
    sheep.$router.go('/pages/order/confirm', {
      data: JSON.stringify({
        items,
      }),
    });
  }

  /**
   * 校验配送方式冲突
   *
   * @param {string[]} spuIds - 商品ID数组
   * @returns {Promise<void>}
   * @throws {Error} 当配送方式冲突或获取商品信息失败时抛出错误
   */
  async function validateDeliveryType(spuIds) {
    // 获取商品信息
    const { data: spuList } = await SpuApi.getSpuListByIds(spuIds.join(','));
    if (isEmpty(spuList)) {
      sheep.$helper.toast('未找到商品信息');
      throw new Error('未找到商品信息');
    }
    // 获取所有商品的配送方式列表
    const deliveryTypesList = spuList.map((item) => item.deliveryTypes);
    // 检查配送方式冲突
    const hasConflict = checkDeliveryConflicts(deliveryTypesList);
    if (hasConflict) {
      sheep.$helper.toast('选中商品支持的配送方式冲突，不允许提交');
      throw new Error('选中商品支持的配送方式冲突，不允许提交');
    }
  }

  /**
   * 检查配送方式列表中是否存在冲突
   * @description
   * 示例场景:
   * A 商品支持：[快递, 自提]
   * B 商品支持：[快递]
   * C 商品支持：[自提]
   *
   * 对比结果:
   * A 和 B：不冲突 (有交集：快递)
   * A 和 C：不冲突 (有交集：自提)
   * B 和 C：冲突 (无交集)
   * @param {Array<Array<number>>} deliveryTypesList - 配送方式列表的数组
   * @returns {boolean} 是否存在冲突
   */
  function checkDeliveryConflicts(deliveryTypesList) {
    for (let i = 0; i < deliveryTypesList.length - 1; i++) {
      const currentTypes = deliveryTypesList[i];
      for (let j = i + 1; j < deliveryTypesList.length; j++) {
        const nextTypes = deliveryTypesList[j];
        // 检查是否没有交集（即冲突）
        const hasNoIntersection = !currentTypes.some((type) => nextTypes.includes(type));
        if (hasNoIntersection) {
          return true;
        }
      }
    }
    return false;
  }

  function onNumberChange(e, cartItem) {
    if (e === 0) {
      cart.delete(cartItem.id);
      return;
    }
    if (cartItem.goods_num === e) return;
    cartItem.goods_num = e;
    cart.update({
      goods_id: cartItem.id,
      goods_num: e,
      goods_sku_price_id: cartItem.goods_sku_price_id,
    });
  }

  async function onDelete() {
    cart.delete(state.selectedIds);
  }

  async function openSkuEditor(item) {
    state.skuEditor.item = item;
    state.skuEditor.selectedId = item.sku?.id;
    state.skuEditor.skus = [];
    state.skuEditor.loading = true;
    state.skuEditor.show = true;
    try {
      const res = await SpuApi.getSpuDetail(item.spu.id);
      state.skuEditor.skus = res?.data?.skus || [];
    } finally {
      state.skuEditor.loading = false;
    }
  }

  async function chooseSku(sku) {
    if (Number(sku.stock || 0) <= 0) {
      sheep.$helper.toast('该规格已售罄');
      return;
    }
    if (sku.id === state.skuEditor.selectedId) {
      state.skuEditor.show = false;
      return;
    }
    const ok = await cart.replaceSku(state.skuEditor.item, sku);
    if (ok) {
      state.skuEditor.show = false;
      sheep.$helper.toast('规格已更新');
    }
  }

  function getCartList() {
    cart.getList();
  }

  onShow(() => {
    getCartList();
  });
</script>

<style lang="scss" scoped>
  :deep(.ui-fixed) {
    height: 72rpx;
  }

  .cart-box {
    width: 100%;

    .cart-header {
      height: 70rpx;
      background-color: #f6f6f6;
      width: 100%;
      position: fixed;
      left: 0;
      top: v-bind('sys_navBar') rpx;
      z-index: 1000;
      box-sizing: border-box;
    }

    .cart-footer {
      height: 100rpx;
      background-color: #fff;

      .pay-btn {
        width: 180rpx;
        height: 70rpx;
        font-size: 28rpx;
        line-height: 28rpx;
        font-weight: 500;
        border-radius: 40rpx;
      }
    }

    .cart-content {
      margin-top: 70rpx;

      .goods-box {
        background-color: #fff;
        position: relative;
      }
      // 下架商品
      .down-box {
        position: absolute;
        left: 0;
        top: 0;
        width: 100%;
        height: 100%;
        background: rgba(#fff, 0.8);
        z-index: 2;
        display: flex;
        justify-content: center;
        align-items: center;
        color: #999;
        font-size: 32rpx;
      }
    }
  }

  .sku-edit-row {
    display: flex;
    justify-content: flex-end;
    padding: 0 24rpx 16rpx;

    .sku-edit-btn {
      font-size: 24rpx;
      color: #70776b;
      border: 1rpx solid #d8d2c8;
      border-radius: 24rpx;
      padding: 6rpx 18rpx;
      background: #fff;
    }
  }

  .sku-editor {
    padding: 32rpx 28rpx 40rpx;
    background: #fff;

    .sku-editor-title {
      font-size: 34rpx;
      font-weight: 600;
      color: #16312b;
      margin-bottom: 24rpx;
    }

    .sku-editor-empty {
      padding: 40rpx 0;
      text-align: center;
      color: #999;
      font-size: 26rpx;
    }

    .sku-editor-list {
      max-height: 60vh;
    }

    .sku-option {
      padding: 20rpx 24rpx;
      margin-bottom: 16rpx;
      border: 1rpx solid #e6e1d8;
      border-radius: 16rpx;
      background: #faf9f6;
    }

    .sku-option-active {
      border-color: #70776b;
      background: #f1f3ee;
    }

    .sku-option-disabled {
      opacity: 0.45;
    }

    .sku-option-name {
      font-size: 28rpx;
      color: #333;
    }

    .sku-option-meta {
      display: flex;
      justify-content: space-between;
      margin-top: 8rpx;
      font-size: 24rpx;
      color: #999;
    }
  }
</style>
