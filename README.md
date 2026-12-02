# ATELIER 品牌直营小程序商城 · atelier-mall

基于 `ruoyi-vue-pro`（Spring Boot 3 / Java 17）+ `yudao-mall-uniapp`（uni-app Vue3）+ Element Plus 后台的**品牌直营小程序商城**独立仓库。

> 本仓库由原三套模板工程（yudao-mall-uniapp / ruoyi-vue-pro / yudao-ui-admin-vue3）中**本项目实际使用的代码**整理而来，脱离原模板目录结构，可独立克隆、构建与部署。
> 底座为 MIT 协议开源项目，二次开发代码与业务数据脚本归本项目所有，详见文末「开源声明」。

## 目录结构

```
atelier-mall/
├── app/       # 前台：uni-app（H5 + 微信小程序）
├── admin/     # 后台：Vue3 + Element Plus（端口 5175）
├── server/    # 后端：Spring Boot 多模块（端口 48080）
├── sql/       # 品牌商城增量建表与种子数据
├── tools/     # 接口联调测试 / 截图脚本（Python + Node）
├── deploy/    # nginx / systemd 部署样例
└── docs/      # PRD 进度评估、本地联调、小程序构建与验收指南
```

## 技术栈

- 后端：Spring Boot 3.5、Java 17、MyBatis-Plus、MySQL 5.7+、Redis、多租户、Mock 支付通道
- 前台：uni-app（Vue3 + Vite + Pinia + luch-request），一套代码输出 H5 与微信小程序
- 后台：Vue3 + TypeScript + Element Plus，后端菜单/权限驱动

## 功能范围

**A 基础商城（A01–A21）**：商品分类/SKU/上下架/库存预警、搜索、购物车、结算下单、模拟支付、订单履约（发货/物流/改地址/取消）、售后退款、礼赠（成年确认/祝福语/收礼人领取）、发票（申请/开票/驳回）、任务奖励、优惠券（发放/分享领取/限领）、会员等级/积分/签到、分销、DIY 装修、店铺配置、客服企微二维码、工作台待办、系统管理。

**B 客户运营（B01–B06）**：来源管理（专属码/落地页/首次来源不覆盖）、动态画像（后台配置题目/选项/标签、前台问卷、修改撤销标签）、标签组与人工打标、会员档案（来源/画像/标签/跟进备注）、组合筛选（同组任一/跨组全部/排除）与 Excel 导出、画像完成度奖励。

**C 企微联动（可联调）**：企微配置、会员↔外部联系人映射、标签同步、成功/失败日志与重试、App 状态查询。

**D 营销日历**：Excel 导入（校验/去重）、目标人群预览、执行快照、执行记录与结果回填。

**E 积分**：积分账户/流水/签到/任务奖励/积分商城、**积分兑券**（扣积分→发券→限兑→失败回滚）。

**F 看板**：交易统计看板 + 客户看板（会员/新增/画像完成/企微关联/来源占比）+ 工作台待办。

## 本地启动

### 0. 依赖

- JDK 17、Maven 3.9+
- Node 20+、pnpm 9+
- MySQL 5.7+、Redis 6+

### 1. 初始化数据库

```bash
# 1) 底座表结构（含系统/会员/商城等基础表）
mysql -uroot -p<password> -e "CREATE DATABASE IF NOT EXISTS ruoyi-vue-pro DEFAULT CHARSET utf8mb4;"
mysql -uroot -p<password> ruoyi-vue-pro < server/sql/mysql/ruoyi-vue-pro.sql

# 2) 品牌商城增量表与种子（按文件名顺序执行）
for f in sql/*.sql; do mysql -uroot -p<password> ruoyi-vue-pro < "$f"; done
```

> 租户编号默认 `1`；接口需带 `tenant-id: 1` 请求头。

### 2. 启动后端

```bash
cd server
mvn -pl yudao-server -am -DskipTests package
java -jar yudao-server/target/yudao-server.jar --spring.profiles.active=local
# 默认 http://127.0.0.1:48080
```

数据源、Redis、微信/企微等配置见 `server/yudao-server/src/main/resources/application-local.yaml`，或通过环境变量覆盖，示例见根目录 `.env.example`。

### 3. 启动后台管理

```bash
cd admin
pnpm install
pnpm dev          # http://127.0.0.1:5175
# 生产构建：pnpm build:prod  -> dist-prod
```

### 4. 启动前台（H5 / 小程序）

```bash
cd app
pnpm install
UNI_INPUT_DIR="$PWD" pnpm dev:h5          # H5 开发
UNI_INPUT_DIR="$PWD" pnpm build:h5        # H5 构建 -> dist/build/h5
UNI_INPUT_DIR="$PWD" pnpm build:mp-weixin # 小程序构建 -> dist/build/mp-weixin
```

微信小程序需在 `app/manifest.json` 替换为正式 AppID，并在微信公众平台配置 request 合法域名与类目资质，详见 `docs/小程序构建与真机验收.md`。

### 5. 默认账号

| 端 | 账号 | 密码 |
|---|---|---|
| 后台 | admin | admin123 |
| 前台会员 | 13800138000 | 123456 |

## 联调测试

`tools/` 下为接口级自动化脚本（Python 标准库，依赖本地后端运行）：

```bash
python3 tools/test_profile_flow.py      # 动态画像
python3 tools/test_archive_flow.py      # 标签/档案/筛选导出
python3 tools/test_marketing_flow.py    # 营销日历
python3 tools/test_wecom_point_flow.py  # 企微 + 积分兑券 + 客户看板
python3 tools/test_share_workbench.py   # 券分享 + 工作台待办
python3 tools/test_source_flow.py       # 来源管理
python3 tools/test_task_flow.py         # 任务奖励
```

## 部署

参考 `deploy/`：nginx 反向代理（`/app-api`、`/admin-api`、`/admin`、H5）+ systemd 服务。生产环境务必替换数据库口令、关闭 Mock 支付、配置 HTTPS 与微信支付证书。

## 开源声明（MIT）

本项目基于以下 MIT 协议开源项目二次开发，**保留其版权声明**：

- [ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro)（后端底座，MIT）
- [yudao-mall-uniapp](https://github.com/yudaocode/yudao-mall-uniapp)（前台商城模板，MIT）
- [yudao-ui-admin-vue3](https://github.com/yudaocode/yudao-ui-admin-vue3)（后台模板，MIT）

对应 LICENSE 文件保留在 `server/LICENSE`、`app/LICENSE`、`admin/LICENSE`（若上游未提供则随仓库说明）。

## 待甲方提供 / 后续可选

- 微信支付商户号、API v3 密钥与证书（当前为 Mock 支付）
- 正式小程序 AppID 与酒类等经营类目资质
- 企业微信 CorpId / AgentId / Secret 与外部联系人权限（C 档真实联调）
- WMS 仓库/入库单、团长分销、AI 助手、自动营销（PRD 可选加项）

## 文档

- `docs/PRD_V1.2_进度评估.md`：PRD 分档完成度、迭代记录与缺口说明
- `docs/本地联调环境与演示数据.md`：本地环境、演示账号、模块入口
- `docs/小程序构建与真机验收.md`：构建、真机验收清单、企微联调说明
