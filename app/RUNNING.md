# 本地运行说明（yudao-mall-uniapp + yudao-server）

> 二次开发（前端改造、接口契约、页面结构、发布清单）见 [SECONDARY-DEV.md](./SECONDARY-DEV.md)。
> 记录本次在本机（macOS / Node 22 / JDK 17 / MySQL 8 / Redis 8）实际跑通的方式。

## 一、前端 yudao-mall-uniapp

工程是 HBuilderX 结构（根目录直接放 `manifest.json`、`pages.json`，没有 `src`）。为了让 CLI 能跑，做了两处改动：

1. `package.json` 增加 uni-app CLI 依赖（版本需与编译器一致）：
   - dependencies：`@dcloudio/uni-app`、`uni-components`、`uni-h5`、`uni-i18n`、`uni-mp-weixin`
   - devDependencies：`@dcloudio/vite-plugin-uni`、`@dcloudio/uni-cli-shared`、`vite@5.2.8`、`sass`
2. 脚本用 `UNI_INPUT_DIR="$PWD"` 指定源码根目录（否则 CLI 默认找 `src/manifest.json` 报错）：

```json
"dev:h5": "UNI_INPUT_DIR=\"$PWD\" uni",
"dev:mp-weixin": "UNI_INPUT_DIR=\"$PWD\" uni -p mp-weixin",
"build:h5": "UNI_INPUT_DIR=\"$PWD\" uni build",
"build:mp-weixin": "UNI_INPUT_DIR=\"$PWD\" uni build -p mp-weixin"
```

启动：

```bash
pnpm install
pnpm dev:h5          # http://localhost:3000
pnpm build:mp-weixin # 产物 dist/build/mp-weixin，用微信开发者工具导入
```

接口地址在 `.env`：`SHOPRO_DEV_BASE_URL=http://127.0.0.1:48080`。

## 二、后端 yudao-server（ruoyi-vue-pro，master-jdk17）

```bash
# 1. 建库并导入基础 SQL（48 张表：system/infra/demo）
mysql -uroot -e "CREATE DATABASE IF NOT EXISTS \`ruoyi-vue-pro\` DEFAULT CHARACTER SET utf8mb4;"
mysql -uroot "ruoyi-vue-pro" < sql/mysql/ruoyi-vue-pro.sql

# 2. 创建应用账号
mysql -uroot -e "CREATE USER IF NOT EXISTS 'yudao'@'localhost' IDENTIFIED BY 'yudao123';
GRANT ALL PRIVILEGES ON \`ruoyi-vue-pro\`.* TO 'yudao'@'localhost'; FLUSH PRIVILEGES;"

# 3. 构建（本地仓库放在工程内，避免写 ~/.m2）
mvn -B -DskipTests -Dmaven.repo.local=$PWD/.m2repo -pl yudao-server -am package   # 约 5 分钟

# 4. 启动（jar 内 yaml 是旧的，用命令行覆盖数据源账号；日志目录也要显式指定）
java -jar yudao-server/target/yudao-server.jar --spring.profiles.active=local \
  --logging.file.name=$PWD/logs/yudao.log \
  --spring.datasource.dynamic.datasource.master.username=yudao \
  --spring.datasource.dynamic.datasource.master.password=yudao123 \
  --spring.datasource.dynamic.datasource.slave.username=yudao \
  --spring.datasource.dynamic.datasource.slave.password=yudao123
```

注意：默认 `pom.xml` 里 **yudao-module-mall / member / pay 模块是注释掉的**，所以当前 jar 只含 system + infra，商城 app-api 接口不存在。

## 三、当前阻塞点：商城 SQL 是付费附件

官方文档 <https://doc.iocoder.cn/mall/build/> 的「2.2 第二步，导入 SQL」指向
`https://t.zsxq.com/15mDotnaB`，附件为 `mall-2025-05-12.sql.zip`，并注明：

> 该 SQL 仅芋道星球成员可使用和商用，否则视为侵权（索赔 100 万，永久追溯）【下载即视为同意】

也就是说：**商城模块的后端代码是 MIT，但建表 + 演示数据的 SQL 不在开源仓库里**（仓库全量 SQL 只有 48 张 system/infra 表，已确认 mall 表不在其中）。
没有它，就无法在本地把「商品/订单/营销」跑出数据，首页会停在「未找到模板」。

另外官方在线演示 <http://mall.yudao.iocoder.cn/> 的接口域名 <http://api-dashboard.yudao.iocoder.cn> 目前返回 404（演示后端已下线），也不能借用。

## 四、可选后续

1. 你若开通了知识星球：下载该 zip，放到项目里，我来导入并开启 mall/member/pay 模块重新构建，做完整联调。
2. 不买星球：仅保留前端可运行 + 小程序可构建（当前状态）。
3. 换一个 SQL 自带的 Apache-2.0 商城（如 lilishop）做完整本地栈对比。
4. 我按后端实体类生成最小 DDL + 塞演示数据，仅用于看 UI（工作量大，数据结构需逐步对齐）。
