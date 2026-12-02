<template>
  <s-layout :title="state.titles[state.type] || '协议'">
    <view class="agreement-page ss-p-20">
      <view class="ss-font-30 font-bold ss-m-b-20">{{ state.titles[state.type] }}</view>
      <view class="ss-font-26 text-gray ss-m-b-20">更新日期：2026 年 12 月 · 演示版，正式发布前须由法务审核定稿</view>
      <view v-for="(block, index) in state.blocks[state.type] || []" :key="index" class="block">
        <view class="ss-font-28 font-bold ss-m-b-8">{{ block.title }}</view>
        <view class="ss-font-26 block-text">{{ block.content }}</view>
      </view>
    </view>
  </s-layout>
</template>

<script setup>
  import { reactive } from 'vue';
  import { onLoad } from '@dcloudio/uni-app';

  const state = reactive({
    type: 'privacy',
    titles: {
      privacy: '隐私政策',
      terms: '用户协议',
      adult: '未成年人保护与酒类销售提示',
    },
    blocks: {
      privacy: [
        {
          title: '一、我们收集的信息',
          content:
            '为完成订单履约，我们会收集您的收货人姓名、手机号、收货地址；为提供会员服务，我们会收集您的手机号、昵称与等级信息。您的画像信息（如偏好、预算）由您自愿填写，可随时在“我的-资料”中修改或删除。',
        },
        {
          title: '二、我们如何使用信息',
          content:
            '用于订单处理、物流配送、售后服务、会员权益发放与您主动订阅的营销触达。未经您同意，我们不会将个人信息用于其他目的，也不会向无关第三方提供。',
        },
        {
          title: '三、营销信息与撤回',
          content:
            '您可在设置中关闭营销消息，或联系客服撤回授权。撤回后不影响此前已完成的交易及已发放权益。',
        },
        {
          title: '四、我们如何保护信息',
          content:
            '我们采用传输加密、访问控制与日志审计等措施保护您的信息；仅在实现业务目的所需的最短期限内保留。',
        },
        {
          title: '五、您的权利',
          content:
            '您有权查询、更正、删除您的个人信息，或要求注销账号。可通过“我的-客服”联系我们，我们将在 15 个工作日内响应。',
        },
      ],
      terms: [
        {
          title: '一、服务说明',
          content:
            '本商城为品牌直营线上商城，提供商品浏览、下单、支付、配送与售后服务。使用本服务即表示您同意本协议。',
        },
        {
          title: '二、账号与订单',
          content:
            '您应使用真实信息注册并妥善保管账号。订单提交后请在规定时间内完成支付，逾期未支付订单将自动取消。',
        },
        {
          title: '三、酒类商品销售合规',
          content:
            '本商城销售的酒类商品仅面向年满 18 周岁的成年人。下单前您须确认已年满 18 周岁；我们保留在配送时要求出示有效身份证件的权利。未成年人请勿购买。',
        },
        {
          title: '四、价格与支付',
          content:
            '商品价格、运费及优惠以下单页面展示为准；支付由微信支付等持牌机构提供，退款按原路退回。',
        },
        {
          title: '五、争议解决',
          content: '因本协议产生的争议，双方应友好协商；协商不成的，提交商城经营所在地有管辖权的人民法院。',
        },
      ],
      adult: [
        {
          title: '酒类商品购买提示',
          content:
            '根据相关法律法规，酒类商品不得向未成年人销售。请您在购买前确认已年满 18 周岁，并在签收时配合出示有效身份证件。',
        },
        {
          title: '理性饮酒',
          content: '过量饮酒有害健康，请理性饮酒，切勿酒后驾车。',
        },
      ],
    },
  });

  onLoad((options) => {
    if (options?.type && state.blocks[options.type]) {
      state.type = options.type;
    }
  });
</script>

<style lang="scss" scoped>
  .agreement-page {
    min-height: 100vh;
    background: #fff;

    .block {
      margin-bottom: 28rpx;
    }

    .block-text {
      line-height: 1.7;
      color: #4a4a4a;
    }
  }
</style>
