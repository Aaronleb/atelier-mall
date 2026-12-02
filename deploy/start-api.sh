#!/bin/bash
# ATELIER Mall API 启动脚本（服务器：47.120.1.217）
set -e
mkdir -p /opt/atelier-mall/logs
exec /usr/bin/java \
  -Xms256m -Xmx512m -XX:MaxMetaspaceSize=320m \
  -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai \
  -jar /opt/atelier-mall/api/yudao-server.jar \
  --spring.profiles.active=local \
  --server.port=48080 \
  --spring.datasource.dynamic.datasource.master.url='jdbc:mysql://127.0.0.1:3306/atelier_mall?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&nullCatalogMeansCurrent=true&rewriteBatchedStatements=true&characterEncoding=utf8' \
  --spring.datasource.dynamic.datasource.master.username=root \
  --spring.datasource.dynamic.datasource.master.password='Aaron123$%^' \
  --spring.datasource.dynamic.datasource.slave.url='jdbc:mysql://127.0.0.1:3306/atelier_mall?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true&nullCatalogMeansCurrent=true&characterEncoding=utf8' \
  --spring.datasource.dynamic.datasource.slave.username=root \
  --spring.datasource.dynamic.datasource.slave.password='Aaron123$%^' \
  --spring.data.redis.host=127.0.0.1 \
  --spring.data.redis.port=6379 \
  --spring.data.redis.password='ckFgtP3MCDJiQmgAaKA1rXUSZTlpskvy' \
  --spring.data.redis.database=1 \
  --logging.file.name=/opt/atelier-mall/logs/api.log \
  >> /opt/atelier-mall/logs/stdout.log 2>&1
