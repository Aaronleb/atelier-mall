import { defineStore } from 'pinia';
import $share from '@/sheep/platform/share';
import { clone, cloneDeep } from '@/sheep/helper/lodash';
import cart from './cart';
import app from './app';
import { showAuthModal } from '@/sheep/hooks/useModal';
import UserApi from '@/sheep/api/member/user';
import PayWalletApi from '@/sheep/api/pay/wallet';
import OrderApi from '@/sheep/api/trade/order';
import CouponApi from '@/sheep/api/promotion/coupon';
import SourceApi from '@/sheep/api/member/source';
import { bindPendingReferral } from '@/sheep/helper/referral';

// 默认用户信息
const defaultUserInfo = {
  avatar: '', // 头像
  nickname: '', // 昵称
  gender: 0, // 性别
  mobile: '', // 手机号
  point: 0, // 积分
};

// 默认钱包信息
const defaultUserWallet = {
  balance: 0, // 余额
};

// 默认订单、优惠券等其他资产信息
const defaultNumData = {
  unusedCouponCount: 0,
  orderCount: {
    allCount: 0,
    unpaidCount: 0,
    undeliveredCount: 0,
    deliveredCount: 0,
    uncommentedCount: 0,
    afterSaleCount: 0,
  },
};

const user = defineStore('user', {
  state: () => ({
    userInfo: clone(defaultUserInfo), // 用户信息
    userWallet: clone(defaultUserWallet), // 用户钱包信息
    isLogin: !!uni.getStorageSync('token'), // 登录状态
    numData: cloneDeep(defaultNumData), // 用户其他数据
    lastUpdateTime: 0, // 上次更新时间
    // Wave 0 冻结上下文恢复契约（FR-020/021/061/070）
    redirectContext: null, // { path, query, taskType } 登录后返回原任务
    sourceContext: null, // { code, entryType, spuId, referrerId, visitTime } 注册前来源与推荐上下文
    giftContext: null, // { giftToken, orderId } 收礼人登录后回到原礼物页
  }),

  actions: {
    /**
     * 记录登录前的任务上下文，保证登录后准确返回原页面而不跳首页
     */
    setRedirectContext(ctx) {
      this.redirectContext = ctx || null;
      if (ctx) {
        uni.setStorageSync('v2RedirectContext', ctx);
      } else {
        uni.removeStorageSync('v2RedirectContext');
      }
    },

    consumeRedirectContext() {
      const ctx = this.redirectContext || uni.getStorageSync('v2RedirectContext') || null;
      this.redirectContext = null;
      uni.removeStorageSync('v2RedirectContext');
      return ctx;
    },

    /**
     * 记录注册前/访问来源上下文（含专属入口与普通推荐参数）
     */
    setSourceContext(ctx) {
      this.sourceContext = ctx ? { ...ctx, visitTime: ctx.visitTime || Date.now() } : null;
      if (this.sourceContext) {
        uni.setStorageSync('v2SourceContext', this.sourceContext);
      } else {
        uni.removeStorageSync('v2SourceContext');
      }
    },

    /**
     * 记录收礼人登录前的礼物上下文
     */
    setGiftContext(ctx) {
      this.giftContext = ctx || null;
      if (ctx) {
        uni.setStorageSync('v2GiftContext', ctx);
      } else {
        uni.removeStorageSync('v2GiftContext');
      }
    },

    consumeGiftContext() {
      const ctx = this.giftContext || uni.getStorageSync('v2GiftContext') || null;
      this.giftContext = null;
      uni.removeStorageSync('v2GiftContext');
      return ctx;
    },
    // 获取用户信息
    async getInfo() {
      const { code, data } = await UserApi.getUserInfo();
      if (code !== 0) {
        return;
      }
      this.userInfo = data;
      return Promise.resolve(data);
    },

    // 获得用户钱包
    async getWallet() {
      const { code, data } = await PayWalletApi.getPayWallet();
      if (code !== 0) {
        return;
      }
      this.userWallet = data;
    },

    // 获取订单、优惠券等其他资产信息
    getNumData() {
      OrderApi.getOrderCount().then((res) => {
        if (res.code === 0) {
          this.numData.orderCount = res.data;
        }
      });
      CouponApi.getUnusedCouponCount().then((res) => {
        if (res.code === 0) {
          this.numData.unusedCouponCount = res.data;
        }
      });
    },

    // 设置 token
    setToken(token = '', refreshToken = '') {
      if (token === '') {
        this.isLogin = false;
        uni.removeStorageSync('token');
        uni.removeStorageSync('refresh-token');
      } else {
        this.isLogin = true;
        uni.setStorageSync('token', token);
        uni.setStorageSync('refresh-token', refreshToken);
        this.loginAfter();
      }
      return this.isLogin;
    },

    // 更新用户相关信息 (手动限流，5 秒之内不刷新)
    async updateUserData() {
      if (!this.isLogin) {
        this.resetUserData();
        return;
      }
      // 防抖，5 秒之内不刷新
      const nowTime = new Date().getTime();
      if (this.lastUpdateTime + 5000 > nowTime) {
        return;
      }
      this.lastUpdateTime = nowTime;

      // 获取最新信息
      await this.getInfo();
      this.getWallet();
      this.getNumData();
      return this.userInfo;
    },

    // 重置用户默认数据
    resetUserData() {
      // 清空 token
      this.setToken();
      // 清空用户相关的缓存
      this.userInfo = clone(defaultUserInfo);
      this.userWallet = clone(defaultUserWallet);
      this.numData = cloneDeep(defaultNumData);
      // 清空购物车的缓存
      cart().emptyList();
    },

    // 登录后，加载各种信息
    async loginAfter() {
      await this.updateUserData();

      // 加载购物车
      cart().getList();
      // 登录后设置全局分享参数
      $share.getShareInfo();

      // 提醒绑定手机号
      if (app().platform.bind_mobile && !this.userInfo.mobile) {
        showAuthModal('changeMobile');
      }

      // 绑定推广员
      $share.bindBrokerageUser();

      // 补绑普通会员推荐关系（V2 FR-070）：登录前缓存的 refCode 在此消费
      bindPendingReferral();

      // 补录来源（PRD B01 / V2 FR-021）：扫码/分享进入后先缓存 code，登录成功后写入首次/最近来源
      const pendingSourceCode =
        uni.getStorageSync('pendingSourceCode') || (this.sourceContext && this.sourceContext.code);
      if (pendingSourceCode) {
        SourceApi.report(pendingSourceCode).then((res) => {
          if (res.code === 0) {
            uni.removeStorageSync('pendingSourceCode');
          }
        });
      }

      // 优先恢复收礼上下文，其次恢复登录前原任务上下文
      const giftCtx = this.consumeGiftContext();
      if (giftCtx && giftCtx.giftToken) {
        uni.redirectTo({ url: `/pages/gift/claim?token=${encodeURIComponent(giftCtx.giftToken)}` });
        return;
      }
      const redirectCtx = this.consumeRedirectContext();
      if (redirectCtx && redirectCtx.path) {
        const qs = redirectCtx.query ? `?${redirectCtx.query}` : '';
        uni.redirectTo({ url: `${redirectCtx.path}${qs}` });
      }
    },

    // 登出系统
    async logout() {
      this.resetUserData();
      return !this.isLogin;
    },
  },
  persist: {
    enabled: true,
    strategies: [
      {
        key: 'user-store',
      },
    ],
  },
});

export default user;