<!-- 装修用户组件：用户卡片 -->
<template>
  <view class="ss-user-info-wrap ss-p-t-50" :style="[bgStyle, { marginLeft: `${data.space}px` }]">
    <view class="member-identity">
      <view class="member-identity__top">
        <view class="left-box ss-flex ss-col-center">
          <view class="avatar-box ss-m-r-24">
            <image
              class="avatar-img"
              :src="
                isLogin && userInfo.avatar
                  ? sheep.$url.cdn(userInfo.avatar)
                  : sheep.$url.static('/static/img/shop/default_avatar.png')
              "
              mode="aspectFill"
              @tap="sheep.$router.go('/pages/user/info')"
            />
          </view>
          <view class="member-copy">
            <view class="nickname-box ss-flex ss-col-center">
              <view class="nick-name">{{ userInfo?.nickname || nickname }}</view>
            </view>
            <view class="member-welcome">
              {{ isLogin ? '欢迎回来，慢慢挑选喜欢的风味' : '登录后查看订单与会员权益' }}
            </view>
          </view>
        </view>
        <button class="ss-reset-button share-button" aria-label="分享会员码" @tap="showShareModal">
          <image class="qrcode-icon" src="/static/icons/iconfont/qrcode.svg" mode="aspectFit" aria-hidden="true" />
        </button>
      </view>
      <view class="member-identity__foot">
        <text class="member-label">ATELIER MEMBER</text>
        <text class="member-type">品牌直营会员</text>
      </view>
    </view>

    <!-- 提示绑定手机号 先隐藏 yudao 需要再修改 -->
    <view
      class="bind-mobile-box ss-flex ss-row-between ss-col-center"
      v-if="isLogin && !userInfo.mobile"
    >
      <view class="ss-flex">
        <text class="cicon-mobile-o" />
        <view class="mobile-title ss-m-l-20"> 点击绑定手机号确保账户安全</view>
      </view>
      <button class="ss-reset-button bind-btn" @tap="onBind">去绑定</button>
    </view>
  </view>
</template>

<script setup>
  /**
   * 用户卡片
   *
   * @property {Number} leftSpace                  - 容器左间距
   * @property {Number} rightSpace                  - 容器右间距
   *
   * @property {String} avatar          - 头像
   * @property {String} nickname          - 昵称
   * @property {String} vip              - 等级
   * @property {String} collectNum        - 收藏数
   * @property {String} likeNum          - 点赞数
   *
   *
   */
  import { computed } from 'vue';
  import sheep from '@/sheep';
  import {
    showShareModal,
    showAuthModal,
  } from '@/sheep/hooks/useModal';

  // 用户信息
  const userInfo = computed(() => sheep.$store('user').userInfo);

  // 是否登录
  const isLogin = computed(() => sheep.$store('user').isLogin);
  // 接收参数
  const props = defineProps({
    // 装修数据
    data: {
      type: Object,
      default: () => ({}),
    },
    // 装修样式
    styles: {
      type: Object,
      default: () => ({}),
    },
    // 头像
    avatar: {
      type: String,
      default: '',
    },
    nickname: {
      type: String,
      default: '请先登录',
    },
    vip: {
      type: [String, Number],
      default: '1',
    },
    collectNum: {
      type: [String, Number],
      default: '1',
    },
    likeNum: {
      type: [String, Number],
      default: '1',
    },
  });

  // 设置背景样式
  const bgStyle = computed(() => {
    // 直接从 props.styles 解构
    const { bgType, bgImg, bgColor } = props.styles;

    // 根据 bgType 返回相应的样式
    return {
      background: bgType === 'img'
        ? `url(${bgImg}) no-repeat top center / 100% 100%`
        : bgColor,
    };
  });

  // 绑定手机号
  function onBind() {
    showAuthModal('changeMobile');
  }
</script>

<style lang="scss" scoped>
  .ss-user-info-wrap {
    box-sizing: border-box;
    padding-right: 32rpx;
    padding-left: 32rpx;
  }

  .member-identity {
    position: relative;
    overflow: hidden;
    padding: 34rpx 30rpx 24rpx;
    border: 1rpx solid rgba(176, 141, 87, 0.35);
    border-radius: 8rpx 28rpx 28rpx 28rpx;
    background: var(--v2-brand-forest);
    box-shadow: var(--v2-shadow-float);

    &::after {
      content: 'A';
      position: absolute;
      right: 22rpx;
      bottom: -48rpx;
      color: rgba(247, 243, 236, 0.045);
      font-family: var(--v2-font-serif);
      font-size: 190rpx;
      line-height: 1;
      pointer-events: none;
    }
  }

  .member-identity__top {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .left-box {
    flex: 1;
    min-width: 0;
  }

  .avatar-box {
    flex-shrink: 0;
    width: 104rpx;
    height: 104rpx;
    border-radius: 50%;
    overflow: hidden;
    border: 3rpx solid var(--v2-brand-brass);
    background: var(--v2-bg-subtle);

    .avatar-img {
      width: 100%;
      height: 100%;
    }
  }

  .member-copy {
    min-width: 0;
  }

  .nick-name {
    font-family: var(--v2-font-serif);
    font-size: 36rpx;
    font-weight: 500;
    letter-spacing: 2rpx;
    color: var(--v2-text-on-dark);
    line-height: 1.3;
  }

  .member-welcome {
    margin-top: 10rpx;
    font-size: 21rpx;
    line-height: 1.5;
    color: var(--v2-text-on-dark-muted);
  }

  .share-button {
    position: relative;
    z-index: 2;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: var(--v2-touch-min);
    height: var(--v2-touch-min);
    margin-left: 12rpx;
    color: var(--v2-text-on-dark);

    .qrcode-icon {
      width: 38rpx;
      height: 38rpx;
    }
  }

  .member-identity__foot {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 30rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid rgba(247, 243, 236, 0.16);
  }

  .member-label {
    color: var(--v2-brand-brass);
    font-size: 19rpx;
    letter-spacing: 3rpx;
  }

  .member-type {
    color: var(--v2-text-on-dark-muted);
    font-size: 20rpx;
    letter-spacing: 1rpx;
  }

  .bind-mobile-box {
    width: 100%;
    min-height: 88rpx;
    margin-top: 16rpx;
    padding: 16rpx 24rpx;
    box-sizing: border-box;
    border-radius: var(--v2-radius-md);
    background: var(--v2-bg-card);

    .cicon-mobile-o,
    .mobile-title {
      color: var(--v2-accent-wine);
    }

    .cicon-mobile-o {
      font-size: 30rpx;
    }

    .mobile-title {
      font-size: 23rpx;
      font-weight: 400;
    }

    .bind-btn {
      width: 120rpx;
      min-height: 64rpx;
      background: var(--v2-brand-forest);
      border-radius: 12rpx;
      font-size: 24rpx;
      font-weight: 500;
      color: var(--v2-text-on-dark);
    }
  }

  @media (max-width: 340px) {
    .member-welcome {
      max-width: 300rpx;
    }

    .member-label {
      letter-spacing: 2rpx;
    }
  }
</style>
