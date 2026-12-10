<!-- 分类展示：second-one 风格（二级分类宫格） -->
<template>
  <view class="sub-category">
    <view class="sub-category__grid">
      <view
        class="sub-category__item"
        v-for="item in props.data[activeMenu].children"
        :key="item.id"
        hover-class="sub-category__item--hover"
        @tap="
          sheep.$router.go('/pages/goods/list', {
            categoryId: item.id,
          })
        "
      >
        <view class="sub-category__thumb">
          <image class="sub-category__img" :src="item.picUrl" mode="aspectFill" />
        </view>
        <view class="sub-category__name">{{ item.name }}</view>
      </view>
    </view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';

  const props = defineProps({
    data: {
      type: Object,
      default: () => ({}),
    },
    activeMenu: [Number, String],
  });
</script>

<style lang="scss" scoped>
  .sub-category {
    padding: var(--v2-space-sm) 0 var(--v2-space-xl);
  }

  .sub-category__grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    column-gap: 20rpx;
    row-gap: 28rpx;
  }

  .sub-category__item {
    display: flex;
    flex-direction: column;
    align-items: center;
    transition: opacity 0.2s ease;
  }

  .sub-category__item--hover {
    opacity: 0.7;
  }

  .sub-category__thumb {
    position: relative;
    width: 100%;
    padding-top: 100%; /* 1:1 占位，兼容小程序 */
    border-radius: 24rpx;
    overflow: hidden;
    background-color: var(--v2-bg-olive-tint);
  }

  .sub-category__img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
  }

  .sub-category__name {
    margin-top: 16rpx;
    width: 100%;
    font-size: 25rpx;
    line-height: 1.4;
    font-weight: var(--v2-fw-medium);
    letter-spacing: 0.5rpx;
    color: var(--v2-text-body);
    text-align: center;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
</style>
