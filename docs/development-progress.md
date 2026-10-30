# 开发进度

更新时间：2026-10-30（Asia/Shanghai）

| 阶段 | 内容 | 状态 |
|---|---|---|
| A1-A14 | 全部计划内源码、配置、测试与文档 | 代码已生成 |
| B1 | JDK 21、Maven、编译、格式检查、JAR 打包 | 测试通过 |
| B2 | Docker Desktop、Compose 配置与依赖容器 | 测试通过 |
| B3 | MySQL 初始化、Mapper、工单事务与审计 | 测试通过 |
| B4 | Spring Security、订单隔离、管理员权限 | 测试通过 |
| B5 | Redis Lua 限流、并发、过期、用户隔离 | 测试通过 |
| B6 | Milvus/etcd/MinIO 容器健康检查 | 测试通过 |
| B7 | 千问 Embedding、维度与真实 RAG | 测试通过 |
| B8 | 千问聊天、Tool Calling、多轮会话 | 测试通过 |
| B9 | Agent 创建草稿、确认及前端完整联调 | 测试通过 |
| B10 | 最新代码全量自动化回归（38 单元 + 9 集成） | 测试通过 |

## 已完成的真实验证

- Microsoft OpenJDK 21.0.13、Maven 3.9.14；`mvn compile`、Spotless 67 个 Java 文件、Spring Boot 可执行 JAR 打包成功。
- 38 个单元/Mock MVC 测试通过，0 failure、0 error、0 skipped。
- Docker Desktop 从 4.65.0 升级至 4.97.0；Docker Engine 29.9.2 可用。
- MySQL 8.0.40、Redis 7.4.2、etcd 3.5.18、Milvus 2.4.17、MinIO 固定镜像均为 healthy。
- 6 个真实依赖集成测试通过：MySQL 2 项、Redis 4 项。
- HTTP 冒烟：健康检查、静态前端、Alice 订单/工单成功；匿名请求 401、跨用户订单 403、普通用户访问管理员接口 403。
- 真实 Qwen Embedding 维度校验、Milvus 重复索引幂等、Top-K 来源检索 3/3 通过。
- 真实 Spring AI Tool Calling 已验证：订单查询调用 `listMyOrders`、`queryOrder`，播放问题调用 `searchKnowledge`。
- 真实工单链路已验证：Agent 创建 DRAFT、确认变为 OPEN、重复确认幂等、Bob 越权 403、非法状态转换 409。
- 同一 conversationId 在 Alice/Bob 间保持用户隔离；聊天接口达到 20 次后返回 HTTP 429。

## 阶段 B 已修复问题

- 修复 `application.yml` 中含环境变量占位符的 flow mapping 解析错误。
- 修复 MVC slice 测试缺少 Mapper/限流依赖的问题，并迁移到 `@MockitoBean`。
- 增加 Maven `integration` profile，避免集成测试被默认标签排除后出现“0 tests”假成功。
- 将已下架的 `minio/minio` 镜像替换为 Milvus 官方 Compose 使用的 `milvusdb/minio` 固定镜像。
- 修复演示账号 BCrypt 哈希与文档密码 `password` 不一致的问题。
- 消除 Redis 固定窗口集成测试跨窗口边界造成的偶发失败。

## 待继续

- 前端复测期间 Docker Desktop 曾短暂重启，恢复后已完成订单、聊天和工单页面验证。
- 旧 Docker WSL 数据未删除，保存在 `C:\Users\he666\AppData\Local\Docker\wsl-backup-20261030-1058`；当前项目使用新建的 Docker WSL 数据盘。
