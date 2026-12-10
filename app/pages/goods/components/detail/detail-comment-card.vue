<!-- 商品评论的卡片 -->
<template>
  <view class="detail-comment-card">
    <view class="card-header ss-flex ss-col-center ss-row-between ss-p-b-30">
      <view class="ss-flex ss-col-center">
        <view class="line"></view>
        <view class="title ss-m-l-20 ss-m-r-10">评价</view>
        <view class="des">({{ state.total }})</view>
      </view>
      <view
        class="ss-flex ss-col-center"
        @tap="sheep.$router.go('/pages/goods/comment/list', { id: goodsId })"
        v-if="state.commentList.length > 0"
      >
        <button class="ss-reset-button more-btn">查看全部</button>
        <text class="cicon-forward" />
      </view>
    </view>
    <!-- 评论列表 -->
    <view class="card-content">
      <view class="comment-box ss-p-y-30" v-for="item in state.commentList" :key="item.id">
        <comment-item :item="item" />
      </view>
      <s-empty
        v-if="state.commentList.length === 0"
        paddingTop="0"
        icon="/static/comment-empty.png"
        text="期待您的第一个评价"
      />
    </view>
  </view>
</template>

<script setup>
  import { reactive, onBeforeMount } from 'vue';
  import sheep from '@/sheep';
  import CommentApi from '@/sheep/api/product/comment';
  import commentItem from './comment-item.vue';

  const props = defineProps({
    goodsId: {
      type: [Number, String],
      default: 0,
    },
  });

  const state = reactive({
    commentList: [], // 评论列表，只展示最近的 3 条
    total: 0, // 总评论数
  });

  async function getComment(id) {
    const { data } = await CommentApi.getCommentPage(id, 1, 3, 0);
    state.commentList = data.list;
    state.total = data.total;
  }

  onBeforeMount(() => {
    getComment(props.goodsId);
  });
</script>

<style lang="scss" scoped>
  .detail-comment-card {
    margin: 20rpx 28rpx;
    padding: 30rpx 28rpx 0;
    border: 1rpx solid var(--v2-border-subtle);
    border-radius: 8rpx 24rpx 24rpx 24rpx;
    background: var(--v2-bg-card);
    .card-header {
      .line {
        width: 28rpx;
        height: 1px;
        background: var(--v2-border-strong, #d3cabd);
        border-radius: 0;
      }

      .title {
        font-family: var(--v2-font-serif, serif);
        font-size: 32rpx;
        font-weight: 500;
        letter-spacing: 2rpx;
        line-height: 1.3;
        color: var(--v2-text-primary, #2e2a27);
      }

      .des {
        font-size: 24rpx;
        color: var(--v2-text-muted, #786f66);
      }

      .more-btn {
        font-size: 24rpx;
        color: var(--ui-BG-Main);
        line-height: normal;
      }

      .cicon-forward {
        font-size: 24rpx;
        line-height: normal;
        color: var(--ui-BG-Main);
        margin-top: 4rpx;
      }
    }
  }
  .comment-box {
    border-bottom: 2rpx solid #eeeeee;
    &:last-child {
      border: none;
    }
  }
</style>
