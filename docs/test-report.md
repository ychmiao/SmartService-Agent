# 测试报告

日期：2026-10-30。阶段：B（全量回归通过）。

## 已通过

| 类别 | 结果 |
|---|---|
| Java | Microsoft OpenJDK 21.0.13.0.2 |
| Maven 编译 | 53 个主源码文件编译成功 |
| 格式检查 | Spotless 检查 67 个 Java 文件通过 |
| 打包 | `smartservice-agent-0.1.0-SNAPSHOT.jar` 构建成功 |
| 单元测试 | 38/38 通过，0 failure、0 error、0 skipped |
| 自动化测试合计 | 47/47 通过：38 个单元测试 + 9 个真实集成测试 |
| MySQL 集成测试 | 2/2 通过：连接、草稿确认与单条审计转换 |
| Redis 集成测试 | 4/4 通过：PING、阈值与隔离、并发原子性、窗口过期 |
| Docker Compose | 配置解析通过；5 个服务全部 healthy |
| HTTP 健康与前端 | `/actuator/health` 200，`/` 200 |
| HTTP Security | 匿名订单 401；Alice 自有订单 200；跨用户订单 403；普通用户访问管理员接口 403 |
| HTTP 业务 | Alice 订单列表、指定订单、工单列表均为 200 |
| Qwen/Milvus | 3/3 通过：Embedding 维度、重复索引幂等、Top-K 来源检索 |
| Agent Tool Calling | 真实调用 `listMyOrders`、`queryOrder`、`searchKnowledge` |
| 工单端到端 | DRAFT 创建、确认 OPEN、重复确认幂等、跨用户隔离、非法转换 409 |
| 聊天限流 | 20 次后第 21 次 HTTP 429 |
| 前端联调 | Alice 登录、6 笔订单展示、聊天订单查询、工单列表展示通过 |

## 环境版本

- Spring Boot 3.5.7、Spring AI 1.1.8、Java 21。
- Docker Desktop 4.97.0、Engine 29.9.2。
- MySQL 8.0.40、Redis 7.4.2-alpine、Milvus 2.4.17、etcd 3.5.18。
- MinIO 使用 `milvusdb/minio:RELEASE.2024-12-18T13-15-44Z`。

## 最新全量回归

2026-10-30 18:26（Asia/Shanghai）完成最新代码全量回归：38 个单元测试和 9 个真实依赖集成测试全部通过，共 47/47，0 failure、0 error、0 skipped。集成测试覆盖 MySQL、Redis、Milvus 与真实 Qwen Embedding。

## 阶段 B 修复记录

1. YAML flow mapping 无法解析环境变量占位符：改为 block mapping。
2. WebMvc 安全测试上下文缺少依赖：补充 `@MockitoBean`。
3. 集成测试默认被 Surefire 排除：增加 `integration` Maven profile，并启用零测试失败保护。
4. MinIO 原 Docker Hub 仓库下架：切换至 Milvus 官方镜像源。
5. 演示 BCrypt 哈希错误：用项目实际 `BCryptPasswordEncoder` 重新生成并更新种子数据。
6. Redis 测试偶发跨固定窗口：测试等待进入新窗口前半段后再断言。

## 说明

异常分支测试会按预期记录 AI、Milvus、Redis 模拟异常堆栈；这不是测试失败。阿里云 Maven 镜像曾提示一个元数据缺少 checksum，但依赖解析、编译和测试均成功。

## 收尾复测说明

Docker Desktop 已恢复，前端与真实 Agent 工单链路已重新验证。最新 `.env` 自动导入修改已包含在本次全量回归中；`target/surefire-reports` 记录了全部 47 个成功结果。
