# 二次开发指南（yudao-mall-uniapp）

> 前提：**不购买杯间酒里知识星球**，商城后端 SQL 用不了，前端单独维护、后端自建或另选。
> 本机运行方式见 [RUNNING.md](./RUNNING.md)。

---

## 0. 先把边界说清楚

| 能力 | 现状 | 说明 |
|---|---|---|
| 前端源码 | ✅ MIT，可商用、可闭源 | 58 个页面、10 个分包、131 个接口定义都是完整的 |
| 小程序构建 | ✅ 通过 | `pnpm build:mp-weixin` 产出 `dist/build/mp-weixin` |
| 后端代码 | ✅ MIT | atelier-mall，含 mall 模块代码 |
| 商城建表 SQL | ❌ 付费 | 星球附件 `mall-2025-05-12.sql.zip`，注明「仅星球成员可使用和商用」 |
| 后端演示数据 | ❌ 无 | 官方演示接口 `api-dashboard.yudao.iocoder.cn` 已 404 |
| 结论 | 前端可直接二次开发 | 后端两种选择：① 自己按契约实现 ② 换 lilishop 等 SQL 自带的后端 |

**所以这份指南的重点是：让前端脱离 yudao 后端也能跑起来。**

---

## 1. 技术栈与工程结构

uni-app（Vue3 + Vite 5）+ Pinia（持久化用 pinia-plugin-persist-uni）+ luch-request + SCSS + easycom 自动组件。

工程是 **HBuilderX 结构**：根目录直接就是源码根，没有 `src/`。CLI 运行必须设置 `UNI_INPUT_DIR`（见 RUNNING.md）。

```
manifest.json     小程序 appid、权限、分包优化
pages.json        58 个页面、tabBar、分包、easycom 规则
.env              接口地址、静态资源、租户等（SHOPRO_ 前缀）
vite.config.js    uni 插件 + 自动读 pages.json 生成路由表
App.vue           启动入口：ShoproInit() → 初始化 app store + 平台
sheep/            业务内核（下面详解）
pages/            页面
uni_modules/      38 个模块（含 lime-painter 海报、mp-html 富文本、z-paging 分页）
static/           本地静态资源
```

`sheep/` 目录：

| 目录 | 作用 | 二次开发要动吗 |
|---|---|---|
| `api/` | 131 个接口定义，按 member/product/promotion/trade/pay/system 分文件 | **要**，换成自己的解析地址 |
| `request/` | luch-request 封装：拦截器、token、401 刷新、loading、错误提示 | **可能要** |
| `config/` | 读 `import.meta.env`，决定 baseUrl / apiPath / staticUrl / tenantId | 要 |
| `store/` | app（装修模板）、user（登录态）、cart、sys（主题）、modal | 可能要 |
| `platform/` | 平台判断、支付、分享、微信 provider | 按需 |
| `router/` | 基于 pages.json 生成路由表，支持 aliasPath | 一般不动 |
| `components/` | `s-*` 业务组件（商品卡、DIY 装修块、结算卡等） | 会加 |
| `ui/` | `su-*` 基础组件（弹窗、tab、number-box、区域选择等） | 会加 |
| `scss/` | 变量、mixins、主题（light/dark）、图标字体 | 要改品牌色 |
| `helper|hooks|libs|url|validate/` | 工具方法、图片 CDN 拼接、校验 | 按需 |

---

## 2. 环境与接口配置（`.env`）

| 变量 | 作用 | 本地开发怎么填 |
|---|---|---|
| SHOPRO_DEV_BASE_URL | 开发环境后端地址（NODE_ENV=development 时生效） | `http://127.0.0.1:48080` |
| SHOPRO_BASE_URL | 正式版后端地址 | 你的生产域名 |
| SHOPRO_TRIAL_BASE_URL | 小程序体验版地址 | 测试环境域名 |
| SHOPRO_API_PATH | 接口前缀，默认 `/app-api` | 与后端保持一致 |
| SHOPRO_STATIC_URL | 静态资源前缀（**所有图片都走它**） | 部署前必须换成自己的 CDN/OSS |
| SHOPRO_H5_URL | H5 站点地址，用于分享链接 | 你的 H5 域名 |
| SHOPRO_UPLOAD_TYPE | `server` 走后端上传 / `client` 前端直传 S3 | 一般 server |
| SHOPRO_WEBSOCKET_PATH | 客服 WebSocket 前缀 | `/infra/ws` |
| SHOPRO_MPLIVE_ON | 小程序直播开关 | 0 |
| SHOPRO_TENANT_ID | 多租户编号 | 1 |

环境判断逻辑在 `sheep/config/index.js`：development 用 DEV 地址；小程序体验版用 TRIAL；正式版用 BASE。H5 和 App 一律走 BASE。

**静态资源是第一个坑**：`sheep/url/index.js` 里 `static()/css()/cdn()` 会给所有相对路径加前缀。默认 `http://test.yudao.iocoder.cn`，你不换掉，正式环境图片全裂。

---

## 3. 请求层契约（对接自有后端的关键）

代码：`sheep/request/index.js`，baseURL = `baseUrl + '/app-api'`，超时 8s。

### 3.1 五条硬性契约，后端必须满足

1. **响应体固定三字段**：`{ code: 0, data: ..., msg: '' }`，`code === 0` 才算成功；界面代码到处在判断 `res.code`。
2. **业务错误也用 200 返回**：401 表示未登录/令牌过期，前端自动刷新令牌；其余 code 弹 toast。
3. **分页参数 `pageNo / pageSize`**，返回 `data: { list: [], total: n }`。
4. **请求头**：`Authorization: Bearer <token>`、`tenant-id`、`terminal`（H5 / MP-WEIXIN 等）、`platform`。
5. **登录接口特殊约定**：URL 含 `/member/auth/` 且返回 `data.accessToken` 时，前端自动写入 token。

### 3.2 custom 选项（每个接口可配）

```js
request({
  url: '/product/spu/page',
  method: 'GET',
  params: { pageNo: 1, pageSize: 10 },
  custom: {
    auth: false,        // true = 未登录直接弹授权弹窗
    isToken: true,      // 是否带 token
    showLoading: false, // 是否显示全局 loading
    showError: true,    // 失败是否 toast
    showSuccess: false, // 成功是否 toast
  },
});
```

### 3.3 换成自己的后端有两条路

- **A. 兼容契约（推荐，零改动前端）**：后端加 `/app-api` 前缀，统一响应包装 + 分页结构 + 401 语义，接口路径尽量沿用附录 A 的命名。
- **B. 改前端适配层**：保留 `sheep/api/*` 的函数签名，把内部 `url` 换掉，页面不用动。

如果后端是 Atelier 体系，A 方案通常只需写一个 `@RestControllerAdvice` 做响应包装 + 一个 `/app-api/**` 的路径前缀。

---

## 4. 认证与登录

| 场景 | 接口 | 说明 |
|---|---|---|
| 手机号 + 密码 | `/member/auth/login` | H5/App 通用 |
| 手机号 + 验证码 | `/member/auth/send-sms-code` → `/member/auth/sms-login` | 需要后端接短信通道 |
| 微信小程序 | `/member/auth/weixin-mini-app-login` | 前端 `uni.login` 拿 code，后端用 appid+secret 换 openid |
| 公众号 H5 | `/member/auth/social-auth-redirect` → `social-login` | 需要 JSAPI 签名接口 |
| 刷新令牌 | `/member/auth/refresh-token?refreshToken=xxx` | 401 时自动调用，带请求队列重放 |
| 登出 | `/member/auth/logout` | |

- token 存 `uni.setStorageSync('token')` / `'refresh-token'`，user store 持久化 key 是 `user-store`。
- 登录成功后 `loginAfter()` 会依次：拉用户信息 → 钱包 → 待付款/待收货数量 → 购物车 → 全局分享参数 → 绑定分销员。
  **自建后端时，这些接口缺一个就可能报错**，建议先全部返回空结构。
- 小程序登录必须在 `manifest.json → mp-weixin.appid` 填你自己的 appid（当前是官方演示的 `wx66186af0759f47c9`）。

---

## 5. 路由、页面与分包

- 58 个页面，主包 4 个 tab：`pages/index/index`（首页）、`category`、`cart`、`user`。
- 10 个分包 root：`pages/goods`、`order`、`user`、`commission`、`app`、`public`、`coupon`、`chat`、`pay`、`activity`。小程序已开 `optimization.subPackages`。
- easycom 规则（`pages.json` 顶部）：
  - `^s-(.*)` → `@/sheep/components/s-$1/s-$1.vue`
  - `^su-(.*)` → `@/sheep/ui/su-$1/su-$1.vue`
  新增组件只要建目录 + 同名 .vue 即可，无需 import。
- 原生 tabBar 被 `uni.hideTabBar()` 隐藏，用的是自定义 `s-tabbar`，所以 tab 图标颜色由装修模板/主题控制。
- 新增页面：在 `pages.json` 加 path（可放分包），页面里用 `sheep.$router.go('/pages/xxx')` 跳转。

---

## 6. DIY 装修体系（首页/个人中心的真相）

首页不是写死的，是渲染 **装修 JSON**：`sheep.$store('app').template.home`（`{ page, navigationBar, components: [{ id, property }] }`）。

- 数据来源：`/promotion/diy-template/used`（默认模板）或 `?templateId=` 预览。
- 没有模板 → 走 `pages/public/error.vue`，就是你现在看到的「未找到模板，请前往后台启用对应模板」。
- 支持 26 种块，映射在 `sheep/components/s-block-item/s-block-item.vue`：

```
基础：SearchBar NoticeBar MenuSwiper MenuList MenuGrid Popover FloatingActionButton
图文：ImageBar Carousel TitleBar MagicCube VideoPlayer Divider HotZone
商品：ProductCard ProductList
营销：PromotionCombination PromotionSeckill PromotionPoint MpLive CouponCard PromotionArticle
用户：UserCard UserOrder UserWallet UserCoupon
```

**二次开发建议**：
1. 先造一份自己的 `home` JSON（可以直接手写，字段照 `s-block-item` 里各组件 props 来）。
2. 想加品牌化模块（如"盲盒专区"），新增 `s-blindbox-block`，在 `s-block-item` 里加一行 `v-if`，再让运营在装修配置里选择。
3. 装修 JSON 的 `page` 是页面背景，`navigationBar` 控制自定义导航栏，改主题色也在这里下发。

---

## 7. 主题与 UI 定制

- 变量：`sheep/scss/_var.scss`；mixin：`_mixins.scss`；主题：`theme/_light.scss`、`_dark.scss`；入口 `sheep/scss/index.scss`（在 App.vue 引入）。
- 主题值来自装修模板 `basic.theme`，默认 `orange`；`sys` store 的 `setTheme()` 切换，`pages.json` 里 `navigationStyle: custom` 全站自定义导航。
- 换品牌色：改 `theme/_light.scss` 里的主色变量 + `s-tabbar`/`s-layout` 用到的色值，最快能看出效果的是 tabbar 和按钮。
- 组件分两类：`s-*` 是业务组件（带接口/业务逻辑），`su-*` 是纯 UI 基础组件，改样式优先动 `su-*`。
- 字体图标在 `sheep/scss/icon`，新增图标按现有字体文件流程加。

---

## 8. 平台能力

| 能力 | 入口 | 依赖后端 |
|---|---|---|
| 支付（微信/支付宝/钱包/模拟） | `sheep/platform/pay.js` | `/pay/order/submit`、`/pay/channel/get-enable-code-list` |
| 分享 / 海报 | `sheep/platform/share.js` + `lime-painter` | 海报二维码 `/member/social-user/wxa-qrcode` |
| 客服 | `pages/chat` | WebSocket `/infra/ws` + `/promotion/kefu-message/*` |
| 订阅消息 | `/member/social-user/get-subscribe-template-list` | 需要小程序后台配置模板 |
| 微信地址导入 | `manifest.json → permission/requiredPrivateInfos: chooseAddress` | 小程序权限 |
| 分销 | `pages/commission` | `/trade/brokerage-*` |

---

## 9. 小程序发布清单

1. `manifest.json → mp-weixin.appid` 换成客户的 appid；`manifest.json → appid`（DCloud 应用标识）保持或重新生成。
2. 微信公众平台配置 **服务器域名**：request / uploadFile / downloadFile / socket 四个白名单，必须是 https 且备案。
3. `.env` 三个地址（BASE/TRIAL/DEV）+ `SHOPRO_STATIC_URL` 换成客户域名；静态图片按文档要求上传到自有 OSS/CDN。
4. 隐私协议：`requiredPrivateInfos: chooseAddress` 要同步在微信后台「用户隐私保护指引」声明。
5. 分包：已开 `optimization.subPackages` + `lazyCodeLoading`；主包体积控制在 2MB 内，`lime-painter/mp-html/z-paging` 都不小，必要时把重页面挪进分包。
6. 真机调试：`urlCheck: false` 只在开发工具生效，真机必须走合法域名。
7. 体验版用 `SHOPRO_TRIAL_BASE_URL`，正式版用 `SHOPRO_BASE_URL`（由 `wx.getAccountInfoSync().miniProgram.envVersion` 自动判断）。

---

## 10. 本次实际踩到的坑（都已解决）

| 坑 | 现象 | 解决 |
|---|---|---|
| HBuilderX 工程结构 | `uni` 报 `ENOENT src/manifest.json` | 脚本加 `UNI_INPUT_DIR="$PWD"` |
| package.json 无 dev 脚本 | 只有 prettier | 补 `@dcloudio/*` 依赖与 `dev:h5 / build:mp-weixin` |
| pnpm 10 默认拦截构建脚本 | esbuild/core-js 的 postinstall 被跳过 | 本次未影响运行；如异常执行 `pnpm approve-builds` |
| 循环 chunk 警告 | 构建时提示 `s-block → app → user` 循环 | 模板自身结构问题，可忽略 |
| `img` 选择器警告 | 小程序不支持 `img` 标签样式 | 忽略，或改 class |
| 后端日志写不进去 | logback 启动即崩 | 启动加 `--logging.file.name=$PWD/logs/yudao.log` |
| 数据库认证失败 | `Access denied for user 'root'` | 建独立账号 `yudao/yudao123`，**jar 内 yaml 是旧的，命令行覆盖生效** |
| 商城 SQL 缺失 | 后端没有 mall 表 | 付费附件，见 RUNNING.md |

---

## 11. 建议的二次开发路线

**第 1 周：让前端对着自己的后端跑通「逛-买」闭环**
1. 后端实现附录 B 的最小接口集（约 25 个），统一响应包装。
2. `.env` 改 `SHOPRO_DEV_BASE_URL`，`pnpm dev:h5` 逐页点。
3. 造一份 `home` 装修 JSON，首页即可正常渲染。

**第 2 周：品牌化 + 营销**
- 换主题色、改 tabbar 图标、替换 `static/` 图片、`SHOPRO_STATIC_URL` 上 OSS。
- 接优惠券（`/promotion/coupon*`）、积分（`/member/point*`）、秒杀/拼团按需。

**第 3 周：盲盒业务**
- 新增 `sheep/api/blindbox/`、`pages/blindbox/*` 分包、`s-blindbox-*` 组件。
- 复用现有：`s-goods-card`、`s-image-banner`、下单结算页（改 `trade/order/settlement` 参数）、`platform/pay.js` 支付。
- 概率/保底/开盒动画自研，建议放在后端做幂等 + 库存预占。

---

## 附录 A：app-api 接口清单（131 个，已按模块归类）

> 来自 `sheep/api/**/*.js`，路径已去掉 `/app-api` 前缀、变量统一成 `{id}`。

```
【会员 member】
/member/auth/login  /member/auth/sms-login  /member/auth/weixin-mini-app-login
/member/auth/logout  /member/auth/refresh-token  /member/auth/send-sms-code
/member/auth/social-login  /member/auth/social-auth-redirect  /member/auth/create-weixin-jsapi-signature
/member/user/get  /member/user/update  /member/user/update-password  /member/user/reset-password
/member/user/update-mobile  /member/user/update-mobile-by-weixin
/member/address/list|get|create|update|delete
/member/sign-in/config/list  /member/sign-in/record/create  /member/sign-in/record/page  /member/sign-in/record/get-summary
/member/point/record/page
/member/social-user/get|bind|unbind|wxa-qrcode|get-subscribe-template-list

【商品 product】
/product/category/list  /product/category/list-by-ids
/product/spu/page  /product/spu/get-detail  /product/spu/list-by-ids
/product/comment/page  /product/favorite/create|delete|page|exits
/product/browse-history/page|delete|clean

【营销 promotion】
/promotion/diy-template/used  /promotion/diy-template/get  /promotion/diy-page/get
/promotion/coupon-template/list|get|page|list-by-ids
/promotion/coupon/page|get|take|get-unused-count
/promotion/seckill-activity/page|get-detail|get-now|list-by-ids  /promotion/seckill-config/list
/promotion/combination-activity/page|get-detail|list-by-ids
/promotion/combination-record/page|get-detail|get-head-list|get-summary
/promotion/point-activity/page|get-detail|list-by-ids
/promotion/reward-activity/get  /promotion/activity/list-by-spu-id
/promotion/article/get  /promotion/kefu-message/list|send

【交易 trade】
/trade/cart/list|add|delete|update-count|update-selected
/trade/order/settlement  /trade/order/settlement-product  /trade/order/create
/trade/order/page  /trade/order/get-detail  /trade/order/get-count  /trade/order/cancel
/trade/order/receive  /trade/order/delete  /trade/order/get-express-track-list
/trade/order/item/create-comment
/trade/after-sale/page|create|get|cancel|delivery  /trade/after-sale-log/list
/trade/delivery/express/list  /trade/delivery/pick-up-store/list|get
/trade/config/get
/trade/brokerage-user/get|bind|get-summary|child-summary-page|get-rank-by-price|rank-page-by-price|rank-page-by-user-count
/trade/brokerage-record/page|get-product-brokerage-price
/trade/brokerage-withdraw/create|get|page

【支付 pay】
/pay/order/submit  /pay/order/get  /pay/channel/get-enable-code-list  /pay/transfer/sync
/pay/wallet/get  /pay/wallet-transaction/page|get-summary
/pay/wallet-recharge/create|page  /pay/wallet-recharge-package/list

【系统 system / infra】
/system/tenant/get-by-website  /system/area/tree  /system/dict-data/type
/infra/file/create  /infra/file/presigned-url
```

## 附录 B：最小可跑接口集（MVP，约 25 个）

想先跑通首页 + 商品 + 购物车 + 下单，后端实现这些就够：

```
/promotion/diy-template/used       首页装修（最关键，缺了就是"未找到模板"）
/product/category/list             分类
/product/spu/page                  商品列表
/product/spu/get-detail            商品详情
/product/comment/page              评价
/promotion/seckill-activity/get-now 秒杀（首页块，可返回 null）
/promotion/diy-page/get            装修页
/member/auth/sms-login             登录
/member/user/get                   我的
/trade/cart/list|add|delete|update-count|update-selected
/trade/order/settlement            结算页
/trade/order/create                下单
/pay/order/submit                  支付
/pay/channel/get-enable-code-list  支付渠道
/trade/order/page|get-detail       订单
/trade/after-sale/page             售后
/member/address/list|create        地址
/system/area/tree                  省市区
```

> 提示：这几个接口先返回**结构正确但数据为空**的响应，前端就不会白屏；再逐个填真实数据，是最快的联调方式。
