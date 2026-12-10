# 杯间酒里 · 小程序视觉与排版规范（V2.2）

> 适用范围：`app/`（uni-app，H5 + 微信小程序）。所有设计令牌集中在
> `app/sheep/scss/theme/_v2-tokens.scss`，排版工具类在 `app/sheep/scss/_typography.scss`。
> 改版原则：**排版优先**——先用字号、字重、行高、字距建立层级，再谈装饰。

## 1. 字体栈

| 用途 | 令牌 | 字体 |
| --- | --- | --- |
| 正文 / UI | `--v2-font-sans` | PingFang SC → HarmonyOS Sans SC → MiSans → 思源黑体 → 微软雅黑 |
| 展示级标题 | `--v2-font-serif` | Songti SC → 思源宋体 → Noto Serif（缺失时回落系统无衬线） |
| 价格 / 数字 | `--v2-font-num` | DIN Alternate → Helvetica Neue → 系统无衬线，统一 `tabular-nums` |

约定：

- 不加载外链字体，避免小程序首屏字体闪烁；仅依赖系统字体。
- 中文标题字重上限 **600**，不使用 `bold` / `700`，避免安卓伪粗体发糊。
- 数字一律等宽（`font-variant-numeric: tabular-nums`），价格切换不跳动。

## 2. 字号阶梯（rpx，设计宽度 750）

| 令牌 | 值 | 用途 |
| --- | --- | --- |
| `--v2-fs-display` | 56 | 品牌主视觉（慎用） |
| `--v2-fs-h1` | 44 | 品牌字标、页面主标题 |
| `--v2-fs-h2` | 36 | 区块标题 |
| `--v2-fs-h3` | 32 | 卡片标题 |
| `--v2-fs-lg` | 30 | 强调正文 |
| `--v2-fs-base` | 28 | 正文 |
| `--v2-fs-sm` | 26 | 次要正文 |
| `--v2-fs-caption` | 24 | 说明文字 |
| `--v2-fs-micro` | 22 | 标签 / 角标 |
| `--v2-fs-eyebrow` | 20 | 英文眉题（大写 + 0.18em 字距） |
| `--v2-fs-price` | 40 | 价格金额 |

行高：`tight 1.2` / `snug 1.38` / `base 1.55` / `relaxed 1.72`。
字距：正文 `0.01em`；中文标题 `0.04em`；英文全大写 `0.1–0.18em`；数字 `0`。

## 3. 色板

| 令牌 | 色值 | 用途 |
| --- | --- | --- |
| `--v2-bg-page` | `#f7f3ec` | 米白纸感主底 |
| `--v2-bg-card` | `#fffdf8` | 卡片（暖白，避免与主底割裂） |
| `--v2-bg-subtle` | `#f0e9de` | 次级面、商品图底 |
| `--v2-brand-forest` | `#263b32` | 酒庄绿，用于会员身份与关键行动 |
| `--v2-brand-olive` | `#6f7669` | 品牌橄榄绿 |
| `--v2-brand-brass` | `#b08d57` | 黄铜细线与会员标识，不作大面积填充 |
| `--v2-text-primary` | `#2e2a27` | 标题 |
| `--v2-text-body` | `#46413d` | 正文 |
| `--v2-text-muted` | `#786f66` | 辅助信息（对比度 ≥ 4.5:1） |
| `--v2-accent-wine` | `#8c534b` | 价格 / 强调 |

## 4. 组件使用约定

- 页面根节点加 `.v2-page`；区块标题用 `.v2-heading`（衬线）或 `.t-h2`。
- 商品卡：图 3:4 透明底产品图 + 暖白内容区；标题 30rpx/500，副标题 24rpx 辅助色，
  价格 36rpx/600 酒红 + 22rpx 货币符号，销量 22rpx。
- 价格容器使用 `inline-flex + align-items: baseline`，避免模板空白符造成 `¥` 与金额间隙。
- 底部 Tab：线性图标 25px（未选中 `#8a8177`，选中橄榄深色），文字 11px / 500 / 0.5px 字距。
- 空状态、错误状态文案统一用「说明发生了什么 + 下一步怎么做」，不使用道歉式表达。

## 5. 验证

```bash
cd app && pnpm build:h5 && pnpm build:mp-weixin
cd .. && node tools/v2/multi_width_audit.js   # 320/375/390/414/430 五档 72 项视觉走查
```

截图输出：`docs/v2/screenshots/`。
