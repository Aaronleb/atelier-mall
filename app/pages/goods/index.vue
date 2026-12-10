<template>
  <view class="v2-page goods-apple-page">
    <s-layout
      :onShareAppMessage="shareInfo"
      navbar="goods"
      :bgStyle="{ color: '#f5f5f7', backgroundColor: '#f5f5f7' }"
    >
      <!-- 标题栏 -->
      <detailNavbar />

      <!-- 骨架屏 -->
      <detailSkeleton v-if="state.skeletonLoading" />
      <!-- 下架/售罄提醒 -->
      <s-empty
        v-else-if="state.goodsInfo === null"
        text="商品不存在或已下架"
        icon="/static/soldout-empty.png"
        showAction
        actionText="再逛逛"
        actionUrl="/pages/goods/list"
      />
      <block v-else>
        <view class="detail-swiper-selector">
          <!-- 商品轮播图  -->
          <su-swiper
            v-if="!state.imageError"
            class="ss-m-b-14"
            isPreview
            :list="formatGoodsSwiper(state.goodsInfo.sliderPicUrls)"
            otStyle="tag"
            imageMode="aspectFit"
            dotCur="bg-mask-40"
            :height="660"
            @image-error="state.imageError = true"
          />
          <view v-else class="goods-image-fallback">
            <view class="fallback-bottle" aria-hidden="true">
              <view class="fallback-bottle-neck" />
              <view class="fallback-bottle-body" />
            </view>
            <view class="fallback-title v2-heading">图片暂未加载</view>
            <view class="fallback-description">您仍可查看酒款信息并选择规格</view>
            <button class="v2-btn-secondary fallback-retry" @tap="state.imageError = false">
              重新加载图片
            </button>
          </view>
          <!-- 限时折扣/会员价的优惠信息 -->
          <view
            class="discount"
            v-if="
              state.settlementSku && state.settlementSku.id && state.settlementSku.promotionPrice
            "
          >
            <image class="disImg" :src="sheep.$url.static('/static/img/shop/goods/dis.png')" />
            <view class="discountCont">
              <view class="disContT">
                <view class="disContT1">
                  <view class="disContT1P">
                    ￥{{ fen2yuan(state.settlementSku.promotionPrice) }}
                  </view>
                  <view class="disContT1End">
                    直降￥
                    {{ fen2yuan(state.settlementSku.price - state.settlementSku.promotionPrice) }}
                  </view>
                </view>
                <view class="disContT2" v-if="state.settlementSku.promotionType === 4">
                  限时折扣
                </view>
                <view class="disContT2" v-else-if="state.settlementSku.promotionType === 6">
                  会员折扣
                </view>
              </view>
              <view class="disContB">
                <view class="disContB1">
                  价格：￥{{ fen2yuan(state.settlementSku.price) }} 丨 剩余：
                  {{ state.settlementSku.stock }}
                </view>
                <view class="disContB2" v-if="state.settlementSku.promotionEndTime > 0">
                  距结束仅剩
                  <s-count-down
                    :tipText="' '"
                    :bgColor="bgColor"
                    :dayText="':'"
                    :hourText="':'"
                    :minuteText="':'"
                    :secondText="' '"
                    :datatime="state.settlementSku.promotionEndTime / 1000"
                    :isDay="false"
                  />
                </view>
              </view>
            </view>
          </view>
          <!-- 价格+标题 -->
          <view class="title-card detail-card">
            <!-- 没有限时折扣/会员价的优惠信息时，展示的价格信息 -->
            <view
              class="ss-flex ss-row-between ss-col-center ss-m-b-26"
              v-if="!state.settlementSku.promotionPrice"
            >
              <view class="price-box ss-flex ss-col-bottom">
                <view class="price-text ss-m-r-16">
                  {{ fen2yuan(state.selectedSku.price || state.goodsInfo.price) }}
                </view>
                <view
                  class="origin-price-text"
                  v-if="state.goodsInfo.marketPrice > state.goodsInfo.price"
                >
                  {{ fen2yuan(state.selectedSku.marketPrice || state.goodsInfo.marketPrice) }}
                </view>
              </view>
              <view class="sales-text">
                {{ formatSales('exact', state.goodsInfo.salesCount) }}
              </view>
            </view>
            <view
              v-if="
                state.couponInfo.length ||
                getRewardActivityRuleItemDescriptions(state.rewardActivity).length
              "
              class="discounts-box ss-flex ss-row-between ss-m-b-28"
            >
              <!-- 查看优惠劵的描述 -->
              <view
                class="tag ss-m-r-10"
                v-for="coupon in state.couponInfo.slice(0, 1)"
                :key="coupon.id"
                @tap="onOpenActivity"
              >
                [劵]满{{ fen2yuanSimple(coupon.usePrice) }}元{{
                  coupon.discountType === 1
                    ? '减' + fen2yuanSimple(coupon.discountPrice) + '元'
                    : '打' + formatDiscountPercent(coupon.discountPercent) + '折'
                }}
              </view>
              <!-- 查看满减送的描述 -->
              <div class="tag-content">
                <view class="tag-box ss-flex">
                  <!-- 最多打印 3 条，所以需要扣除优惠劵已打印的 -->
                  <view
                    v-for="item in getRewardActivityRuleItemDescriptions(
                      state.rewardActivity,
                    ).slice(0, 3 - state.couponInfo.slice(0, 1).length)"
                    :key="item"
                    class="tag ss-m-r-10"
                    @tap="onOpenActivity"
                  >
                    <text>{{ item }}</text>
                  </view>
                </view>
              </div>
              <!-- 领取优惠劵的按钮 -->
              <view
                class="get-coupon-box ss-flex ss-col-center ss-m-l-20"
                @tap="onOpenActivity"
                v-if="state.couponInfo.length"
              >
                <view class="discounts-title ss-m-r-8">领券</view>
                <text class="cicon-forward"></text>
              </view>
            </view>
            <view class="title-text ss-line-2 ss-m-b-6">{{ state.goodsInfo.name }}</view>
            <view class="subtitle-text ss-line-1">{{ state.goodsInfo.introduction }}</view>
          </view>

          <!-- 功能卡片 -->
          <view class="detail-cell-card detail-card ss-flex-col">
            <detail-cell-sku
              v-model="state.selectedSku.goods_sku_text"
              :sku="state.selectedSku"
              @tap="state.showSelectSku = true"
            />
          </view>

          <!-- V2 酒类属性真实条件渲染：仅当后端返回真实属性时展示，无数据绝不展示占位或虚构评分/年份 -->
          <view
            v-if="state.goodsInfo.wineAttributes && state.goodsInfo.wineAttributes.length > 0"
            class="detail-card wine-info-card"
          >
            <view class="wine-info-title v2-heading">酒款信息</view>
            <view
              v-for="attr in state.goodsInfo.wineAttributes"
              :key="attr.label"
              class="wine-info-row"
            >
              <text class="wine-info-label">{{ attr.label }}</text>
              <text class="wine-info-value">{{ attr.value }}</text>
            </view>
          </view>

          <!-- 规格与数量弹框 -->
          <s-select-sku
            :goodsInfo="state.goodsInfo"
            :show="state.showSelectSku"
            @addCart="onAddCart"
            @buy="onBuy"
            @change="onSkuChange"
            @close="state.showSelectSku = false"
          />
        </view>

        <!-- 评价 -->
        <detail-comment-card class="detail-comment-selector" :goodsId="state.goodsId" />
        <!-- 详情 -->
        <detail-content-card
          class="detail-content-selector"
          :content="state.goodsInfo.description"
        />

        <!-- 活动跳转：拼团/秒杀/砍价活动 -->
        <detail-activity-tip
          v-if="state.activityList.length > 0"
          :activity-list="state.activityList"
        />

        <!-- 详情 tabbar -->
        <detail-tabbar class="detail-purchase-bar" v-model="state.goodsInfo">
          <view class="buy-box ss-flex ss-col-center ss-p-r-20" v-if="state.goodsInfo.stock > 0">
            <button
              class="ss-reset-button add-btn ui-Shadow-Main"
              @tap="state.showSelectSku = true"
            >
              加入购物车
            </button>
            <button
              class="ss-reset-button buy-btn ui-Shadow-Main"
              @tap="state.showSelectSku = true"
            >
              立即购买
            </button>
          </view>
          <view class="buy-box ss-flex ss-col-center ss-p-r-20" v-else>
            <button class="ss-reset-button disabled-btn" disabled> 已售罄 </button>
          </view>
        </detail-tabbar>

        <!-- 满减送/限时折扣活动弹窗 -->
        <s-activity-pop
          v-model="state"
          :show="state.showActivityModel"
          @close="state.showActivityModel = false"
          @get="onTakeCoupon"
        />
      </block>
    </s-layout>
  </view>
</template>

<script setup>
  import { reactive, computed } from 'vue';
  import { onLoad, onPageScroll } from '@dcloudio/uni-app';
  import sheep from '@/sheep';
  import CouponApi from '@/sheep/api/promotion/coupon';
  import ActivityApi from '@/sheep/api/promotion/activity';
  import FavoriteApi from '@/sheep/api/product/favorite';
  import RewardActivityApi from '@/sheep/api/promotion/rewardActivity';
  import {
    formatSales,
    formatGoodsSwiper,
    fen2yuan,
    fen2yuanSimple,
    formatDiscountPercent,
    getRewardActivityRuleItemDescriptions,
  } from '@/sheep/hooks/useGoods';
  import detailNavbar from './components/detail/detail-navbar.vue';
  import detailCellSku from './components/detail/detail-cell-sku.vue';
  import detailTabbar from './components/detail/detail-tabbar.vue';
  import detailSkeleton from './components/detail/detail-skeleton.vue';
  import detailCommentCard from './components/detail/detail-comment-card.vue';
  import detailContentCard from './components/detail/detail-content-card.vue';
  import detailActivityTip from './components/detail/detail-activity-tip.vue';
  import { isEmpty } from '@/sheep/helper/lodash';
  import SpuApi from '@/sheep/api/product/spu';

  onPageScroll(() => {});
  import OrderApi from '@/sheep/api/trade/order';
  import { SharePageEnum } from '@/sheep/helper/const';

  const bgColor = {
    bgColor: '#E93323',
    Color: '#fff',
    width: '44rpx',
    timeTxtwidth: '16rpx',
    isDay: true,
  };
  const isLogin = computed(() => sheep.$store('user').isLogin);
  let state = reactive({
    goodsId: 0,
    skeletonLoading: true, // SPU 加载中
    imageError: false,
    goodsInfo: {}, // SPU 信息
    showSelectSku: false, // 是否展示 SKU 选择弹窗
    selectedSku: {}, // 选中的 SKU
    settlementSku: {}, // 结算的 SKU：由于 selectedSku 不进行默认选中，所以初始使用结算价格最低的 SKU 作为基础展示
    showModel: false, // 是否展示 Coupon 优惠劵的弹窗
    couponInfo: [], // 可领取的 Coupon 优惠劵的列表
    showActivityModel: false, // 【满减送/限时折扣】是否展示 Activity 营销活动的弹窗
    rewardActivity: {}, // 【满减送】活动
    activityList: [], // 【秒杀/拼团/砍价】可参与的 Activity 营销活动的列表
  });

  // 规格变更
  function onSkuChange(e) {
    state.selectedSku = e;
    state.settlementSku = e;
  }

  // 单规格商品兜底：没有属性可选时直接使用唯一 SKU
  function resolveSingleSku(e) {
    if (e && e.id) {
      return e;
    }
    const skus = state.goodsInfo.skus || [];
    if (skus.length !== 1) {
      return e;
    }
    return {
      ...skus[0],
      goods_num: (e && e.goods_num) || 1,
    };
  }

  // V2：规格库存联动与最小/最大购买量校验
  function validateSkuPurchase(e) {
    if (!e || !e.id) {
      sheep.$helper.toast('请选择商品规格');
      return false;
    }
    const stock = Number(e.stock ?? 0);
    const num = Number(e.goods_num ?? 0);
    if (stock <= 0 || state.goodsInfo.soldOut) {
      sheep.$helper.toast('该规格已售罄，请选择其他规格');
      return false;
    }
    if (num < 1) {
      sheep.$helper.toast('购买数量不能少于 1 件');
      return false;
    }
    if (num > stock) {
      sheep.$helper.toast(`库存不足，当前规格最多可购 ${stock} 件`);
      return false;
    }
    return true;
  }

  // 添加购物车
  function onAddCart(e) {
    e = resolveSingleSku(e);
    if (!validateSkuPurchase(e)) {
      return;
    }
    sheep.$store('cart').add(e);
    state.showSelectSku = false;
  }

  // 立即购买
  function onBuy(e) {
    e = resolveSingleSku(e);
    if (!validateSkuPurchase(e)) {
      return;
    }
    sheep.$router.go('/pages/order/confirm', {
      data: JSON.stringify({
        items: [
          {
            skuId: e.id,
            count: e.goods_num,
            categoryId: state.goodsInfo.categoryId,
          },
        ],
      }),
    });
  }

  // 打开营销弹窗
  function onOpenActivity() {
    state.showActivityModel = true;
  }

  // 立即领取优惠劵
  async function onTakeCoupon(id) {
    const { code } = await CouponApi.takeCoupon(id);
    if (code !== 0) {
      return;
    }
    uni.showToast({
      title: '领取成功',
    });
    setTimeout(() => {
      getCoupon();
    }, 1000);
  }

  const shareInfo = computed(() => {
    if (isEmpty(state.goodsInfo)) return {};
    return sheep.$platform.share.getShareInfo(
      {
        title: state.goodsInfo.name,
        image: sheep.$url.cdn(state.goodsInfo.picUrl),
        desc: state.goodsInfo.introduction,
        params: {
          page: SharePageEnum.GOODS.value,
          query: state.goodsInfo.id,
        },
      },
      {
        type: 'goods', // 商品海报
        title: state.goodsInfo.name, // 商品名称
        image: sheep.$url.cdn(state.goodsInfo.picUrl), // 商品主图
        price: fen2yuan(state.goodsInfo.price), // 商品价格
        original_price: fen2yuan(state.goodsInfo.marketPrice), // 商品原价
      },
    );
  });

  async function getCoupon() {
    const { code, data } = await CouponApi.getCouponTemplateList(state.goodsId, 2, 10);
    if (code === 0) {
      state.couponInfo = data;
    }
  }

  async function getSettlementByIds(ids) {
    let { data, code } = await OrderApi.getSettlementProduct(ids);
    if (code !== 0 || data.length !== 1) {
      return;
    }
    data = data[0];

    // 补充 SKU 的价格信息
    state.goodsInfo.skus.forEach((sku) => {
      data.skus.forEach((item) => {
        if (sku.id === item.id) {
          sku.promotionType = item.promotionType;
          sku.promotionPrice = item.promotionPrice;
          sku.promotionId = item.promotionId;
          sku.promotionEndTime = item.promotionEndTime;
        }
      });
    });

    // 选择有 promotionPrice 且最小的
    state.settlementSku = state.goodsInfo.skus
      .filter((sku) => sku.stock > 0 && sku.promotionPrice > 0)
      .reduce((prev, curr) => (prev.promotionPrice < curr.promotionPrice ? prev : curr), []);

    // 设置满减送活动
    if (data.rewardActivity) {
      state.rewardActivity = data.rewardActivity;
      //获取活动时间
      getActivityTime(state.rewardActivity.id);
    }
  }

  //获取活动时间
  async function getActivityTime(id) {
    const { code, data } = await RewardActivityApi.getRewardActivity(id);
    if (code === 0) {
      // console.log('获取到的活动 数据', data)
      state.rewardActivity.startTime = data.startTime;
      state.rewardActivity.endTime = data.endTime;
    }
  }

  onLoad((options) => {
    // 非法参数
    if (!options.id) {
      state.goodsInfo = null;
      state.skeletonLoading = false;
      return;
    }
    state.goodsId = options.id;
    // 1. 加载商品信息
    SpuApi.getSpuDetail(state.goodsId).then((res) => {
      if (res.code !== 0 || !res.data) {
        state.goodsInfo = null;
        state.skeletonLoading = false;
        return;
      }
      // 加载到商品
      state.skeletonLoading = false;
      state.imageError = false;
      state.goodsInfo = res.data;
      // 获取结算信息
      getSettlementByIds(state.goodsId);
      // 加载是否收藏
      if (isLogin.value) {
        FavoriteApi.isFavoriteExists(state.goodsId, 'goods').then((res) => {
          if (res.code !== 0) {
            return;
          }
          state.goodsInfo.favorite = res.data;
        });
      }
    });

    // 2. 加载优惠劵信息
    getCoupon();

    // 3. 加载营销活动信息
    ActivityApi.getActivityListBySpuId(state.goodsId).then((res) => {
      if (res.code !== 0) {
        return;
      }
      state.activityList = res.data;
    });
  });
</script>

<style lang="scss" scoped>
  @import '@/sheep/scss/theme/_v2-tokens.scss';

  /* Apple-inspired detail skin; all overrides stay local to this page. */
  .goods-apple-page {
    --v2-bg-page: #f5f5f7;
    --v2-bg-card: #ffffff;
    --v2-bg-subtle: #f5f5f7;
    --v2-bg-olive-tint: #f5f5f7;
    --v2-text-primary: #1d1d1f;
    --v2-text-body: #1d1d1f;
    --v2-text-secondary: #6e6e73;
    --v2-text-muted: #6e6e73;
    --v2-text-faint: #86868b;
    --v2-text-on-dark: #ffffff;
    --v2-accent-wine: #1d1d1f;
    --v2-border-subtle: rgba(0, 0, 0, 0.06);
    --v2-border-strong: rgba(0, 0, 0, 0.08);
    --v2-font-serif: var(--v2-font-sans);
    --v2-shadow-card: 0 8rpx 28rpx rgba(0, 0, 0, 0.045);

    background: #f5f5f7;
    color: #1d1d1f;
    letter-spacing: 0;
  }

  .goods-apple-page :deep(.page-app) {
    background-color: #f5f5f7 !important;
  }

  .goods-image-fallback {
    min-height: 640rpx;
    padding: 80rpx 48rpx;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: var(--v2-bg-subtle);
    color: var(--v2-text-body);
  }

  .fallback-bottle {
    position: relative;
    width: 96rpx;
    height: 192rpx;
    margin-bottom: 36rpx;
  }

  /* 瓶帽 */
  .fallback-bottle::before {
    content: '';
    position: absolute;
    top: 0;
    left: 30rpx;
    width: 36rpx;
    height: 16rpx;
    border-radius: 4rpx 4rpx 2rpx 2rpx;
    background: var(--v2-brand-olive-dark);
  }

  .fallback-bottle-neck {
    position: absolute;
    top: 14rpx;
    left: 34rpx;
    width: 28rpx;
    height: 50rpx;
    background: var(--v2-brand-olive-light);
  }

  .fallback-bottle-body {
    position: absolute;
    bottom: 0;
    left: 0;
    width: 96rpx;
    height: 138rpx;
    border-radius: 22rpx 22rpx 14rpx 14rpx;
    background: var(--v2-brand-olive-light);
  }

  /* 酒标 */
  .fallback-bottle-body::after {
    content: 'A';
    position: absolute;
    top: 46rpx;
    left: 16rpx;
    right: 16rpx;
    height: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 2rpx;
    background: var(--v2-bg-card);
    color: var(--v2-brand-olive-dark);
    font-family: var(--v2-font-serif);
    font-size: 18rpx;
    line-height: 1;
    letter-spacing: 0;
  }

  .fallback-title {
    font-size: 34rpx;
    margin-bottom: 12rpx;
  }

  .fallback-description {
    font-size: 26rpx;
    color: var(--v2-text-secondary);
    margin-bottom: 32rpx;
  }

  .fallback-retry {
    min-width: 260rpx;
  }

  .detail-swiper-selector {
    :deep(.ui-swiper) {
      background: var(--v2-bg-subtle);
    }
  }

  .detail-card {
    background-color: var(--v2-bg-card);
    margin: 20rpx 28rpx;
    border: 0;
    border-radius: 28rpx;
    box-shadow: var(--v2-shadow-card);
    overflow: hidden;
  }

  // 价格标题卡片
  .title-card {
    padding: 34rpx 30rpx 32rpx;
    .price-box {
      align-items: baseline;

      .price-text {
        display: flex;
        align-items: baseline;
        font-size: 54rpx;
        font-weight: 600;
        letter-spacing: 0;
        color: var(--v2-accent-wine);
        line-height: 1.05;
        font-family: var(--v2-font-num);
        font-variant-numeric: tabular-nums;
        font-feature-settings: 'tnum' 1;

        &::before {
          content: '￥';
          font-size: 26rpx;
          font-weight: 500;
          margin-right: 2rpx;
          transform: translateY(-4rpx);
        }
      }

      .origin-price-text {
        font-size: 24rpx;
        font-weight: 400;
        text-decoration: line-through;
        color: var(--v2-text-faint);
        font-family: var(--v2-font-num);

        &::before {
          content: '￥';
        }
      }
    }

    .sales-text {
      padding: 8rpx 14rpx;
      border-radius: 8rpx;
      background: var(--v2-bg-olive-tint);
      font-size: 22rpx;
      font-weight: 400;
      letter-spacing: 0.5rpx;
      color: var(--v2-text-secondary);
      font-variant-numeric: tabular-nums;
    }

    .discounts-box {
      .tag-content {
        flex: 1;
        min-width: 0;
        white-space: nowrap;
      }

      .tag-box {
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .tag {
        flex-shrink: 0;
        padding: 4rpx 10rpx;
        font-size: 24rpx;
        font-weight: 500;
        border-radius: 4rpx;
        color: var(--ui-BG-Main);
        background: var(--ui-BG-Main-tag);
      }

      .discounts-title {
        font-size: 24rpx;
        font-weight: 500;
        color: var(--ui-BG-Main);
        line-height: normal;
      }

      .cicon-forward {
        color: var(--ui-BG-Main);
        font-size: 24rpx;
        line-height: normal;
        margin-top: 4rpx;
      }
    }

    .title-text {
      font-family: var(--v2-font-sans);
      font-size: 38rpx;
      font-weight: 600;
      letter-spacing: 0;
      line-height: 1.35;
      color: var(--v2-text-primary);
    }

    .subtitle-text {
      margin-top: 10rpx;
      font-size: 25rpx;
      font-weight: 400;
      color: var(--v2-text-muted);
      line-height: 1.55;
    }
  }

  .wine-info-card {
    padding: 30rpx 28rpx;
  }

  .wine-info-title {
    margin-bottom: 18rpx;
    font-size: 31rpx;
    color: var(--v2-text-primary);
  }

  .wine-info-row {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 32rpx;
    padding: 18rpx 0;
    font-size: 26rpx;
    line-height: 1.5;
  }

  .wine-info-row:not(:last-child) {
    border-bottom: 1rpx solid var(--v2-border-subtle);
  }

  .wine-info-label {
    flex-shrink: 0;
    color: var(--v2-text-muted);
  }

  .wine-info-value {
    color: var(--v2-text-primary);
    text-align: right;
  }

  /* Floating navigation */
  .goods-apple-page :deep(.icon-box) {
    width: 176rpx;
    height: 88rpx;
    border: 1rpx solid rgba(0, 0, 0, 0.05);
    border-radius: 999rpx;
    background: rgba(255, 255, 255, 0.88);
    box-shadow: 0 6rpx 20rpx rgba(0, 0, 0, 0.08);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .goods-apple-page :deep(.icon-box .icon-button) {
    width: 88rpx;
    height: 88rpx;
    align-items: center;
  }

  .goods-apple-page :deep(.detail-tab-card .tab-item) {
    height: 88rpx;
  }

  .goods-apple-page :deep(.detail-tab-card .tab-title) {
    color: #6e6e73;
    font-size: 28rpx;
  }

  .goods-apple-page :deep(.detail-tab-card .cur-tab-title) {
    color: #1d1d1f;
    font-weight: 600;
  }

  .goods-apple-page :deep(.detail-tab-card .tab-line) {
    bottom: 12rpx;
    width: 40rpx;
    height: 4rpx;
    background: #263b32;
  }

  /* SKU and wine information */
  .goods-apple-page :deep(.detail-cell-wrap) {
    min-height: 104rpx;
    padding: 0 28rpx;
  }

  .goods-apple-page :deep(.detail-cell-wrap .cell-content) {
    color: #1d1d1f;
    font-weight: 500;
  }

  .goods-apple-page :deep(.detail-cell-wrap .right-forwrad-icon) {
    color: #263b32;
  }

  .wine-info-title {
    font-family: var(--v2-font-sans);
    font-weight: 600;
    letter-spacing: 0;
  }

  /* Reviews */
  .goods-apple-page :deep(.detail-comment-card),
  .goods-apple-page :deep(.detail-content-card) {
    border: 0;
    border-radius: 28rpx;
    background: #ffffff;
    box-shadow: var(--v2-shadow-card);
  }

  .goods-apple-page :deep(.detail-comment-card .card-header .line),
  .goods-apple-page :deep(.detail-content-card .card-header .line) {
    display: none;
  }

  .goods-apple-page :deep(.detail-comment-card .card-header),
  .goods-apple-page :deep(.detail-content-card .card-header) {
    margin-left: 0 !important;
  }

  .goods-apple-page :deep(.detail-comment-card .card-header .title),
  .goods-apple-page :deep(.detail-content-card .card-header .title) {
    margin-left: 0 !important;
    color: #1d1d1f;
    font-family: var(--v2-font-sans);
    font-size: 32rpx;
    font-weight: 600;
    letter-spacing: 0;
  }

  .goods-apple-page :deep(.detail-comment-card .card-header .des) {
    color: #86868b;
  }

  .goods-apple-page :deep(.detail-comment-card .card-header > .ss-flex:last-child) {
    min-height: 88rpx;
  }

  .goods-apple-page :deep(.detail-comment-card .more-btn) {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    min-width: 88rpx;
    min-height: 88rpx;
    padding: 0;
    background: transparent;
    color: #263b32;
    font-size: 24rpx;
  }

  .goods-apple-page :deep(.detail-comment-card .card-header .cicon-forward) {
    color: #263b32;
  }

  .goods-apple-page :deep(.detail-comment-card .comment-box) {
    border-bottom: 1rpx solid rgba(0, 0, 0, 0.06);
  }

  .goods-apple-page :deep(.detail-comment-card .comment-box:last-child) {
    border-bottom: 0;
  }

  .goods-apple-page :deep(.detail-comment-card .user) {
    align-items: center;
  }

  .goods-apple-page :deep(.detail-comment-card .avatar) {
    width: 64rpx;
    height: 64rpx;
    background: #f5f5f7;
  }

  .goods-apple-page :deep(.detail-comment-card .nickname) {
    flex: 1;
    min-width: 0;
    overflow: hidden;
    color: #1d1d1f;
    font-weight: 500;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .goods-apple-page :deep(.detail-comment-card .user > view:last-child) {
    flex-shrink: 0;
  }

  .goods-apple-page :deep(.detail-comment-card .content) {
    width: 100%;
    color: #1d1d1f;
    font-size: 26rpx;
    line-height: 1.6;
  }

  .goods-apple-page :deep(.detail-comment-card .content-img) {
    overflow: hidden;
    border-radius: 16rpx;
  }

  .goods-apple-page :deep(.detail-comment-card .reply-box) {
    border-radius: 16rpx;
    background: #f5f5f7;
  }

  .goods-apple-page :deep(.detail-comment-card .reply-title),
  .goods-apple-page :deep(.detail-comment-card .reply-content) {
    color: #6e6e73;
  }

  .goods-apple-page :deep(.detail-content-card .card-content) {
    color: #46464a;
    font-size: 26rpx;
    line-height: 1.7;
  }

  /* Purchase bar and its safe-area background */
  .goods-apple-page :deep(.detail-purchase-bar .ui-fixed-bg),
  .goods-apple-page :deep(.detail-purchase-bar .ui-fixed-bottom),
  .goods-apple-page :deep(.detail-purchase-bar .inset-bottom) {
    background: rgba(255, 255, 255, 0.94) !important;
  }

  .goods-apple-page :deep(.detail-purchase-bar .ui-tabbar-box) {
    border-top: 0;
    background: rgba(255, 255, 255, 0.94);
    box-shadow: 0 -1rpx 0 rgba(0, 0, 0, 0.06);
    -webkit-backdrop-filter: saturate(180%) blur(20px);
    backdrop-filter: saturate(180%) blur(20px);
  }

  .goods-apple-page :deep(.detail-purchase-bar .ui-tabbar) {
    background: transparent;
  }

  .goods-apple-page :deep(.detail-purchase-bar .detail-tabbar-item) {
    color: #6e6e73;
  }

  // 购买
  .buy-box {
    gap: 12rpx;
    padding-left: 16rpx;
    .add-btn {
      width: 204rpx;
      min-height: 88rpx;
      border: 0;
      border-radius: 999rpx;
      background: #f5f5f7;
      box-shadow: none;
      color: var(--v2-brand-forest);
      font-weight: 500;
      font-size: 26rpx;
    }

    .buy-btn {
      width: 204rpx;
      min-height: 88rpx;
      border-radius: 999rpx;
      background: var(--v2-brand-forest);
      box-shadow: none;
      color: var(--v2-text-on-dark);
      font-weight: 500;
      font-size: 26rpx;
    }

    .disabled-btn {
      width: 420rpx;
      min-height: 88rpx;
      border-radius: 999rpx;
      background: #e8e8ed;
      box-shadow: none;
      color: #86868b;
    }
  }

  .model-box {
    height: 60vh;

    .model-content {
      height: 56vh;
    }

    .title {
      font-size: 36rpx;
      font-weight: 600;
      color: var(--v2-text-primary, #2e2a27);
    }

    .subtitle {
      font-size: 26rpx;
      font-weight: 500;
      color: var(--v2-text-primary, #2e2a27);
    }
  }

  // 限时折扣
  .discount {
    width: 750rpx;
    height: 100rpx;
    // background-color: red;
    overflow: hidden;
    position: relative;
  }

  .disImg {
    width: 750rpx;
    height: 100rpx;
    position: absolute;
    top: 0;
    z-index: -1;
  }

  .discountCont {
    width: 680rpx;
    height: 90rpx;
    margin: 10rpx auto 0 auto;
    // background-color: gold;
  }

  .disContT {
    width: 680rpx;
    height: 50rpx;
    display: flex;
    justify-content: space-between;
  }

  .disContT1 {
    width: 400rpx;
    height: 50rpx;
    // background-color: green;
    display: flex;
    justify-content: flex-start;
    align-items: center;
  }

  .disContT2 {
    width: 200rpx;
    height: 50rpx;
    line-height: 50rpx;
    // background-color: gold;
    font-size: 30rpx;
    text-align: end;
    color: white;
    font-weight: 600;
    font-style: oblique 20deg;
    letter-spacing: 0.1rem;
  }

  .disContT1P {
    color: white;
    font-weight: 600;
    font-size: 28rpx;
  }

  .disContT1End {
    // width: 180rpx;
    padding: 0 10rpx;
    height: 30rpx;
    line-height: 28rpx;
    text-align: center;
    font-weight: 600;
    background-color: white;
    color: #16312b;
    font-size: 23rpx;
    border-radius: 20rpx;
    margin-left: 10rpx;
  }

  .disContB {
    width: 680rpx;
    height: 40rpx;
    display: flex;
    justify-content: space-between;
    font-size: 20rpx;
    color: white;
    align-items: center;
  }

  .disContB1 {
    width: 300rpx;
    height: 40rpx;
    line-height: 40rpx;
  }

  .disContB2 {
    width: 300rpx;
    height: 40rpx;
    line-height: 40rpx;
    display: flex;
    justify-content: flex-end;
  }
</style>
