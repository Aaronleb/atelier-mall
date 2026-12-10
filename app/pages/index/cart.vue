<template>
  <view class="v2-page cart-apple-page">
    <s-layout
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
      tabbar="/pages/index/cart"
      title="购物车"
    >
    <s-empty
      v-if="state.list.length === 0"
      icon="/static/icons/iconfont/cart.svg"
      text="购物车还是空的，去挑选一杯喜欢的酒吧"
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
                color="var(--v2-brand-forest)"
                style="transform: scale(0.8)"
                @tap.stop="onSelectSingle(item.id)"
              />
            </label>
            <view v-if="isItemInvalid(item) && !state.editMode" class="down-box">
              {{ getItemInvalidText(item) }}
            </view>
            <s-goods-item
              class="cart-goods-item"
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
              :titleWidth="300"
              priceColor="var(--v2-accent-wine)"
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
          </view>
          <!-- 修改规格：独立一行，避免作为 flex 子项挤压商品卡导致按钮/卡片越过屏幕右边缘 -->
          <view v-if="!state.editMode" class="sku-edit-row">
            <button class="ss-reset-button sku-edit-btn" @tap="openSkuEditor(item)">
              修改规格
            </button>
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
                color="var(--v2-brand-forest)"
                style="transform: scale(0.8)"
                @tap.stop="onSelectAll"
              />
              <view class="ss-m-l-8"> 全选</view>
            </label>
            <text class="total-label">合计：</text>
            <view class="text-price price-text">
              {{ fen2yuan(state.totalPriceSelected) }}
            </view>
          </view>
          <view class="footer-right">
            <button v-if="state.editMode" class="ss-reset-button pay-btn" @tap="onDelete">
              删除
            </button>
            <button v-else class="ss-reset-button pay-btn" @tap="onConfirm">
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
  </view>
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
    return (
      item.spu.status !== 1 || Number(item.spu.stock || 0) <= 0 || Number(item.sku.stock || 0) <= 0
    );
  }

  function getItemInvalidText(item) {
    if (item?.invalidReason) return item.invalidReason;
    if (!item?.spu || item.spu.status !== 1) return '该商品已下架';
    if (!item?.sku || Number(item.sku.stock || 0) <= 0 || Number(item.spu.stock || 0) <= 0)
      return '该商品已售罄';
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
      sheep.$helper.toast(
        `【${stockExceeded.spu?.name || '商品'}】库存不足，最多可购 ${
          stockExceeded.sku?.stock || 0
        } 件`,
      );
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
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  /* Apple-inspired cart skin; all overrides stay local to this page. */
  .cart-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #86868b;
    --v2-text-on-dark: #ffffff;
    --v2-brand-forest: #263b32;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.055);
    --v2-border-strong: rgba(0, 0, 0, 0.12);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .cart-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  :deep(.ui-fixed) {
    height: 72rpx;
  }

  :deep(.empty-icon) {
    width: 96rpx;
    height: 96rpx;
  }

  .cart-box {
    width: 100%;

    .cart-header {
      min-height: 88rpx;
      background-color: var(--v2-bg-page);
      border-bottom: 1rpx solid var(--v2-border-subtle);
      width: 100%;
      position: fixed;
      left: 0;
      top: v-bind('sys_navBar') rpx;
      z-index: 1000;
      box-sizing: border-box;

      .header-left {
        color: var(--v2-text-secondary);
      }

      .goods-number {
        margin: 0 8rpx;
        color: var(--v2-brand-forest);
        font-family: var(--v2-font-num);
        font-weight: 600;
      }

      .header-right button {
        min-width: 88rpx;
        min-height: 64rpx;
        color: var(--v2-brand-forest);
        font-size: 25rpx;
      }
    }

    .cart-footer {
      min-height: 124rpx;
      padding-bottom: env(safe-area-inset-bottom, 0px);
      border-top: 1rpx solid var(--v2-border-subtle);
      background-color: var(--v2-bg-card);
      box-shadow: 0 -8rpx 24rpx rgba(38, 59, 50, 0.05);

      .footer-left {
        min-width: 0;
        color: var(--v2-text-secondary);
      }

      .price-text {
        color: var(--v2-accent-wine);
        font-family: var(--v2-font-num);
        font-size: 38rpx;
        font-weight: 600;
        font-variant-numeric: tabular-nums;
      }

      .pay-btn {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 184rpx;
        min-height: 88rpx;
        padding: 0 24rpx;
        background: var(--v2-brand-forest);
        color: var(--v2-text-on-dark);
        font-size: 27rpx;
        line-height: 1.3;
        font-weight: 600;
        border-radius: 999rpx;
        box-shadow: 0 6rpx 16rpx rgba(38, 59, 50, 0.16);
      }
    }

    .cart-content {
      margin-top: 88rpx;

      .goods-box {
        background: var(--v2-bg-card);
        border: 0;
        border-radius: 28rpx;
        box-shadow: var(--v2-shadow-card);
        overflow: hidden;
        position: relative;

        > .ss-flex {
          width: 100%;
          min-width: 0;
          box-sizing: border-box;
        }

        .cart-goods-item {
          flex: 1;
          min-width: 0;
        }

        :deep(.ss-order-card-warp) {
          width: 100%;
          min-width: 0;
          padding: 28rpx 24rpx 28rpx 0;
          background: transparent;
          box-sizing: border-box;
        }

        :deep(.img-box) {
          flex-shrink: 0;
          border-radius: 20rpx;
          background: #f5f5f7;
        }

        :deep(.box-right) {
          width: auto !important;
          min-width: 0;
        }

        :deep(.title-text) {
          color: #1d1d1f;
          font-weight: 600;
          letter-spacing: 0;
        }

        :deep(.spec-text),
        :deep(.total-text) {
          color: #86868b;
        }

        :deep(.uni-numbox__value) {
          width: 64rpx;
          color: #1d1d1f;
          font-size: 28rpx;
          font-weight: 500;
        }

        :deep(.cicon-move-round),
        :deep(.cicon-add-round) {
          color: #263b32;
        }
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
        color: var(--v2-text-muted, #786f66);
        font-size: 32rpx;
      }
    }
  }

  .sku-edit-row {
    display: flex;
    justify-content: flex-end;
    width: 100%;
    box-sizing: border-box;
    padding: 0 24rpx 16rpx;

    .sku-edit-btn {
      min-height: 56rpx;
      padding: 6rpx 22rpx;
      border: 0;
      border-radius: 999rpx;
      background: #f5f5f7;
      color: #263b32;
      font-size: 23rpx;
      font-weight: 500;
    }
  }

  .sku-editor {
    padding: 36rpx 30rpx 44rpx;
    background: var(--v2-bg-card);

    .sku-editor-title {
      font-family: var(--v2-font-serif);
      font-size: 34rpx;
      font-weight: 500;
      color: var(--v2-text-primary);
      margin-bottom: 24rpx;
    }

    .sku-editor-empty {
      padding: 40rpx 0;
      text-align: center;
      color: var(--v2-text-muted);
      font-size: 26rpx;
    }

    .sku-editor-list {
      max-height: 60vh;
    }

    .sku-option {
      padding: 20rpx 24rpx;
      margin-bottom: 16rpx;
      border: 1rpx solid var(--v2-border-subtle);
      border-radius: 14rpx;
      background: var(--v2-bg-page);
    }

    .sku-option-active {
      border-color: var(--v2-brand-forest);
      background: var(--v2-bg-olive-tint);
    }

    .sku-option-disabled {
      opacity: 0.45;
    }

    .sku-option-name {
      font-size: 28rpx;
      color: var(--v2-text-primary);
    }

    .sku-option-meta {
      display: flex;
      justify-content: space-between;
      margin-top: 8rpx;
      font-size: 24rpx;
      color: var(--v2-text-muted);
    }
  }

  .cart-apple-page :deep(.empty-visual) {
    border-radius: 50%;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .cart-apple-page :deep(.empty-text) {
    color: #6e6e73;
    line-height: 1.6;
  }

  .cart-apple-page :deep(.empty-btn) {
    min-height: 88rpx;
    border-radius: 999rpx;
    background: #263b32;
    box-shadow: 0 6rpx 16rpx rgba(38, 59, 50, 0.16);
    font-weight: 600;
    letter-spacing: 0;
  }

  .cart-apple-page :deep(.u-tabbar__content) {
    background: rgba(255, 255, 255, 0.94) !important;
    box-shadow: 0 -1rpx 0 rgba(0, 0, 0, 0.06);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .cart-apple-page :deep(.u-tabbar-item::before) {
    display: none;
  }

  .cart-apple-page :deep(.u-tabbar-item__text) {
    color: #86868b !important;
    font-weight: 500;
    letter-spacing: 0;
  }

  .cart-apple-page :deep(.u-tabbar-item--active .u-tabbar-item__text) {
    color: #263b32 !important;
    font-weight: 600;
  }

  .cart-apple-page :deep(.u-tabbar-item:not(.u-tabbar-item--active) .u-page__item__slot-icon) {
    filter: grayscale(1);
    opacity: 0.65;
  }
</style>
