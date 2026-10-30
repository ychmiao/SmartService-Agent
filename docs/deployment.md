# Windows 阶段 B 部署指南

当前不要执行。本指南仅供收到“开始测试部署”后使用。

1. 验证 `java -version` 为 21、`mvn -version` 使用同一 JDK；安装 Docker Desktop 并启用 WSL2。
2. 复制 `.env.example` 为 `.env`，设置强 MySQL 密码和真实千问 Key；不要提交 `.env`。
3. 执行 `docker compose config` 静态检查，然后 `docker compose up -d`。用 `docker compose ps` 等待 MySQL、Redis、etcd、MinIO、Milvus 健康。
4. Compose 首次创建 MySQL 卷时会顺序执行 `schema.sql/seed.sql`。已有卷不会重跑；不要随意删除生产卷。
5. 在当前 PowerShell 会话导入 `.env` 中的变量（避免把密钥打印到日志），执行 `mvn spring-boot:run`。
6. 以 admin 调用 `POST /api/admin/knowledge/reindex`，确认文件数、Chunk 数和维度。
7. 浏览 `http://localhost:8080`，仅本机演示。生产需 HTTPS 反向代理、OIDC/JWT、Secret Manager、备份、监控和网络隔离。

排障顺序：端口占用 → 容器健康日志 → MySQL 权限/时区 → Redis PING → Milvus 19530 → Embedding 模型与维度 → Chat 模型工具调用能力。Milvus 控制端口、MinIO 和 etcd 未暴露到宿主机，减少攻击面。

如果日志出现 `Access denied for user 'smartservice'`，通常是已有 MySQL 数据卷中的用户密码与当前 `.env` 不一致。保留数据的情况下，可使用本地 root 密码重置应用用户（不要删除数据卷）：

```powershell
docker compose exec -T mysql mysql -uroot -plocal_root_change_me -e "ALTER USER 'smartservice'@'%' IDENTIFIED BY 'local_app_change_me'; GRANT ALL PRIVILEGES ON smartservice.* TO 'smartservice'@'%'; FLUSH PRIVILEGES;"
```

然后确认 IDEA 启动配置中的 `MYSQL_USERNAME=smartservice`、`MYSQL_PASSWORD=local_app_change_me` 与 `.env` 一致，再重启 Spring Boot。
