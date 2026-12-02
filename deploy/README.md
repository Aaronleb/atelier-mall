# 部署说明（阿里云 47.120.1.217）


## 零、当前状态（2026-11-30 已停止）

服务已手动停止，公网 18094/18095/18096 均不可访问，内存已释放（可用内存从 ~40MB 回到 ~850MB）。

- 后端：`systemctl stop atelier-mall`（状态 inactive，仍 enabled）
- nginx：`/etc/nginx/conf.d/nginx-atelier-mall.conf` 已改名为 `.disabled` 并 reload

**恢复运行：**

```bash
mv /etc/nginx/conf.d/nginx-atelier-mall.conf.disabled /etc/nginx/conf.d/nginx-atelier-mall.conf
nginx -t && nginx -s reload
systemctl start atelier-mall
```

**彻底禁止开机自启（可选）：**

```bash
systemctl disable atelier-mall
```

## 一、部署架构

```
用户浏览器
   ├── :18094  商城 H5（小程序同构的 uni-app H5 版）
   ├── :18095  管理后台（Element Plus 版）
   └── :18096  管理后台（Vben5 版）
          │
          └── nginx（同机）── /app-api、/admin-api ──→ 127.0.0.1:48080
                                                          │
                                              Spring Boot (yudao-server)
                                                          │
                                        MySQL 5.7 (库: atelier_mall)
                                        Redis  3.2 (db=1)
```

## 二、服务器上有什么

| 项目 | 路径/配置 |
|---|---|
| 程序目录 | `/opt/atelier-mall/` |
| 后端 jar | `/opt/atelier-mall/api/yudao-server.jar` |
| H5 静态 | `/opt/atelier-mall/web/` |
| Element 后台 | `/opt/atelier-mall/admin-element/` |
| Vben 后台 | `/opt/atelier-mall/admin-vben/` |
| 日志 | `/opt/atelier-mall/logs/{stdout.log,api.log}` |
| 启动脚本 | `/opt/atelier-mall/start-api.sh` |
| systemd 服务 | `/etc/systemd/system/atelier-mall.service` |
| nginx 配置 | `/etc/nginx/conf.d/nginx-atelier-mall.conf` |
| 数据库 | MySQL 库 `atelier_mall`（root/Aaron123$%^）|
| Redis | 127.0.0.1:6379，密码见 start-api.sh，使用 `db=1` 隔离 |

## 三、常用运维命令

```bash
systemctl status atelier-mall     # 状态
systemctl restart atelier-mall    # 重启后端
tail -f /opt/atelier-mall/logs/api.log
nginx -t && nginx -s reload       # 重载 nginx
```

## 四、发布新版本

```bash
# 本地构建后同步（示例）
rsync -a --delete yudao-mall-uniapp/dist/build/h5/ aaron:/opt/atelier-mall/web/
rsync -a --delete yudao-ui-admin-vue3/dist-prod/ aaron:/opt/atelier-mall/admin-element/
rsync -a --delete yudao-ui-admin-vben/apps/web-antd/dist/ aaron:/opt/atelier-mall/admin-vben/
rsync -a ruoyi-vue-pro/yudao-server/target/yudao-server.jar aaron:/opt/atelier-mall/api/
ssh aaron 'chmod -R a+rX /opt/atelier-mall/web /opt/atelier-mall/admin-element /opt/atelier-mall/admin-vben; systemctl restart atelier-mall; nginx -s reload'
```

## 五、部署时为适配做的调整

1. **数据库**：MySQL 8 导出后把 `utf8mb4_0900_ai_ci` 换成 `utf8mb4_general_ci`，导入 MySQL 5.7 成功（124 张表）。
2. **静态资源改相对路径**：
   - H5 `.env`：`SHOPRO_BASE_URL=`、`SHOPRO_STATIC_URL=local`
   - H5 `sheep/store/app.js`：`cdnurl=''`、`filesystem='public'`（原为七牛 CDN，会拼错图片地址）
   - 数据库里的商品/装修图片 URL 统一改成 `/static/demo/...` 相对路径
   - Element `.env.prod`：`VITE_BASE_URL=''`，API 走同源 `/admin-api`
   - Vben `.env.production`：`VITE_GLOB_API_URL=/admin-api`
3. **验证码**：两套后台的登录页都关闭了验证码（`VITE_APP_CAPTCHA_ENABLE=false`），后端 local profile 本身也关闭。
4. **内存**：服务器 1.8G 内存且已有 MySQL/Redis/多个站点，新增 2G swap；JVM 限制 `-Xms256m -Xmx512m`。
5. **租户**：登录租户名 `ATELIER`（id=1）。

## 六、公网访问（已放行）

安全组已放行 18094 / 18095 / 18096，公网实测通过。

- 商城 H5：<http://47.120.1.217:18094/>
- 管理后台（Element）：<http://47.120.1.217:18095/>，admin / admin123
- 管理后台（Vben5）：<http://47.120.1.217:18096/>，admin / admin123