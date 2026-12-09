# AGENTS.md

面向在本仓库工作的编码 Agent。项目是「杯间酒里」品牌直营小程序商城的独立交付仓，底座来自 ruoyi-vue-pro / yudao-mall-uniapp / yudao-ui-admin-vue3。

## 仓库结构与真实入口

- `server/`：Spring Boot 3.5 / Java 17 多模块后端，运行入口 `yudao-server`，端口 `48080`。
- `app/`：uni-app（Vue3 + Vite）前台，**HBuilderX 结构，根目录就是源码根，没有 `src/`**；业务内核在 `sheep/`，页面在 `pages/`，路由统一注册在 `pages.json`。
- `admin/`：Vue3 + Element Plus 管理后台，接口走 `/admin-api`；`sql/` 增量 SQL；`tools/` 联调/截图脚本；`docs/` PRD、契约、Runbook。
- 后端默认只编译 `system`、`infra`、`member`、`pay`、`mall`（product/promotion/trade/trade-api/statistics）。`server/pom.xml` 与 `server/yudao-server/pom.xml` 中 bpm/crm/erp/ai 等模块处于注释状态，改这些目录不会生效；启用需同时放开两处。
- `server/yudao-ui/*` 是上游模板残留（vue2/vben/admin-uniapp 等），不是本项目后台；真实后台是 `/admin`，勿改 `server/yudao-ui/`。

## 常用命令

### 后端

```bash
cd server
mvn -pl yudao-server -am -DskipTests compile   # 快速编译门禁
mvn -pl yudao-server -am -DskipTests package   # 产物 yudao-server/target/yudao-server.jar
java -jar yudao-server/target/yudao-server.jar --spring.profiles.active=local
```

- 跑单个测试类（模块写全相对路径；`-am` 会带上没有匹配测试的模块，必须加 `failIfNoTests=false`）：

```bash
mvn -pl yudao-module-mall/yudao-module-trade -am \
  -Dtest=TradeOrderUpdateServiceTest -DfailIfNoTests=false test
```

- 单测走 `BaseDbUnitTest` + H2 + `unit-test` profile，DDL 在各模块 `src/test/resources/sql/create_tables.sql`。新增表/Mapper 必须同步补这份测试 DDL，否则测试上下文启动失败。
- `application-local.yaml` 默认 MySQL 库 `ruoyi-vue-pro`、账号 `yudao/yudao123`、Redis `6379`，并开启安全 mock 与 Mock 支付。根目录 `.env.example` **不会被自动加载**（项目没有 dotenv 机制）；覆盖配置用 `--spring.xxx=` 或 Spring 环境变量。
- 所有 `/app-api`、`/admin-api` 请求都要带 `tenant-id: 1`，否则多租户拦截器会让查询为空或报错。
- Trade 的错误码常量在 `yudao-module-mall/yudao-module-trade-api/.../enums/ErrorCodeConstants.java`，不在 `yudao-module-trade` 里。

### 后台 admin

```bash
cd admin
pnpm install          # 要求 Node >= 22.22.1、pnpm >= 10.28
pnpm dev              # 读 .env.local，后端指向 http://localhost:48080
pnpm lint             # eslint + stylelint + prettier 全量检查
pnpm ts:check         # vue-tsc，慢且吃内存
pnpm build:prod       # 产物 dist-prod
```

- 开发端口取 `VITE_PORT`；当前提交的 env 文件里没有该变量，Vite 会落到默认 `5173`（README 写的 5175 已过时），以启动日志为准。
- 菜单/按钮权限由数据库 seed SQL 决定（`sql/seed-menu-*.sql`），只加前端路由不会出现入口。

### 前台 app

```bash
cd app
cp .env.example .env   # 必需：仓库不提交 .env，缺失时运行会提示“请检查.env配置文件”
pnpm install
pnpm dev:h5            # http://127.0.0.1:3000
pnpm build:h5          # -> dist/build/h5
pnpm build:mp-weixin   # -> dist/build/mp-weixin
```

- 不要手写裸 `uni` 命令；`package.json` 脚本已注入 `UNI_INPUT_DIR="$PWD"`，否则 uni 会去找 `src/manifest.json` 并报错。
- easycom：`s-*` → `sheep/components/s-*/`，`su-*` → `sheep/ui/su-*/`。新页面必须登记到 `pages.json`（多数在分包中）。
- 前端请求契约：`/app-api` 前缀、响应 `{ code, data, msg }` 且 `code === 0` 为成功、分页 `pageNo/pageSize` → `{ list, total }`、未登录/令牌过期用 401；详见 `app/SECONDARY-DEV.md`。

### 数据库与 SQL

```bash
# 底座表结构
mysql ... < server/sql/mysql/ruoyi-vue-pro.sql

# 商城 74 张表：上游商城 SQL 是付费附件，仓库用脚本从 DO 类生成
python3 tools/gen_ddl.py
mysql ... < sql/mall-ddl.sql

# V2 脚本必须按序执行，并显式指定 utf8mb4
for f in sql/v2/v2_0{0..7}_*.sql; do
  mysql --default-character-set=utf8mb4 ... < "$f"
done
```

- 所有 SQL 都要 `--default-character-set=utf8mb4`，否则中文菜单、规则、审计文案会乱码。
- V2 顺序为 `v2_00` → `v2_07`。`sql/v2/README.md` 未列的 `v2_08_brand_cleanup.sql`（品牌清理、隐藏 infra/审计菜单）与 `v2_09_fix_mojibake.sql`（乱码修复）是交付清理脚本，按需执行。
- 新业务表必须有 `tenant_id`；除 `gen_ddl.py` 的全量 DDL 外，新增表还要在 `sql/` 提供增量脚本。
- `mall_v2_rule_config.frozen=0` 是“未冻结安全态”：积分抵扣、推荐积分、团长佣金会被运行时拦截。演示中“不抵扣/不发积分”可能不是 bug，不要擅自改为 `1`。

## 验证与回归

```bash
# 后端需先运行在 48080，且已导入 V1/V2 SQL 与演示数据
python3 tools/v2/uat_suite.py --base-url http://127.0.0.1:48080 --tenant-id 1

# V1 单模块脚本（README 另列多个）
python3 tools/test_profile_flow.py

# 前端视觉走查：先 cd app && pnpm build:h5，再回仓库根目录
node tools/v2/multi_width_audit.js   # 需 Chrome 或 CHROME_BIN；API 48080、静态服务 3000
```

- 各 lane 脚本（`tools/v2/test_lane_*.py`）默认端口 48081–48086；对同一后端回归时统一传 `--base-url`。
- UAT/闭环脚本会真实下订单、退款、调积分，建议在可重建的本地库执行。
- 本地 MySQL 同时承载演示数据与用户手工测试数据。禁止为清理测试数据直接 `DELETE`/`TRUNCATE` 订单、支付、会员等全表；清理前先 `mysqldump` 备份，或使用独立测试库/租户。

## V2 约定（改 V2 前必读）

- 先读 `docs/v2/dev-contracts.md`：泳道目录所有权、菜单 ID 号段（5100–5699）、错误码号段，以及 `TradeAfterSaleRefundHandler`、`MemberRegisteredEvent`、积分幂等接口等扩展点都是冻结契约，不要越界修改共享热点文件。
- 退款后的积分冲正、礼赠回滚、推荐扣回都必须在各自 Handler 内按 `idempotentKey` 实现幂等。
- V2 前台视觉令牌在 `app/sheep/scss/theme/_v2-tokens.scss`（米白/橄榄绿/深棕灰），与模板默认橙色主题不同。
- 外部真实联调与上线前置见 `docs/v2/wave3-external-cutover-and-uat-runbook.md`；Mock 支付成功不等于真实支付验收。
- API、数据表、角色权限总表见 `docs/v2/delivery-api-db-rbac.md`。

## 其他

- 提交信息遵循 Conventional Commits（`fix(v2): ...`、`feat(v2-wave2): ...`），type 白名单在 `admin/.commitlintrc.json`；仓库没有安装 git hook，需要自觉。
- `docs/v1/*` 中的 `yudao-mall-uniapp`、`yudao-ui-admin-vue3` 等路径是拆分前模板目录，现在分别对应 `app/`、`admin/`。
