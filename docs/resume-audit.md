# SmartService-Agent 简历技术真实性审查

> 审查依据：`docs/resume.md`、`README.md`、`pom.xml`、`AGENTS.md`、`src/main/java`、`src/main/resources`、`sql`、`knowledge`、`src/test` 和 `docs` 设计文档。
>
> 本次没有执行测试或启动外部依赖。历史 `docs/test-report.md` 与 `docs/development-progress.md` 只作为仓库中的历史记录，不等同于本次验证。

## 评级规则

| 等级 | 含义 |
|---|---|
| A | 本次有真实代码和可核验的真实测试证据 |
| B | 代码已经实现，但本次没有重新进行真实环境验证 |
| C | 只实现了部分能力，或存在明确边界 |
| D | 当前代码中没有实现，不能写成项目事实 |

## 简历技术真实性表

| 简历技术/能力 | 真实实现位置 | 用途 | 当前评级 | 面试表述建议 |
|---|---|---|---|---|
| Java 21 | `pom.xml` 的 `java.version` | 项目编译目标 | B | 说“项目目标版本为 Java 21”；不要声称本次已编译验证 |
| Spring Boot 3.5.7 | `pom.xml` parent | Web、配置、依赖注入 | B | 版本真实，测试状态单独说明 |
| Spring AI 1.1.8 | `pom.xml` BOM；`AgentModelGateway` | ChatClient、工具调用、记忆 | B | 已有实现，外部模型协议需现场验证 |
| Spring Security | `SecurityConfig`、`DatabaseUserDetailsService` | HTTP Basic、角色授权、无状态认证 | B | 控制器和服务层均有权限边界 |
| MyBatis | `mapper/*.java`、`@MapperScan` | 参数化 SQL、订单/工单/知识清单访问 | B | 能解释 Mapper 到数据库的调用过程 |
| MySQL/InnoDB | `sql/schema.sql`、`TicketServiceImpl` | 订单、工单、审计和知识索引清单 | B | 事务、唯一索引、条件更新是真实设计 |
| Redis | `RateLimitServiceImpl`、`rate-limit.lua` | 聊天固定窗口限流 | B | Redis 故障采用 fail-closed，聊天返回 503 |
| Redis Lua | `src/main/resources/redis/rate-limit.lua` | 原子 INCR、EXPIRE、额度判断 | B | 不要说成滑动窗口；当前是固定窗口 |
| Milvus | `MilvusConfig`、`KnowledgeServiceImpl`、`application.yml` | 向量存储和相似度检索 | B | 配置了 `IVF_FLAT` + `COSINE`，未声称已本次验证 |
| RAG | `KnowledgeServiceImpl.search/reindex`、`KnowledgeTools` | 知识分块、Embedding、检索、来源返回 | B | 真实实现，但 MySQL 与 Milvus 没有分布式事务 |
| Embedding | `EmbeddingModel`、`validateDimension` | 将知识和查询映射为向量 | B | 有维度探针；默认维度由配置控制 |
| ChatClient | `AgentModelGateway.execute` | 组织提示词、用户输入、工具和记忆 | B | 模型负责选择工具，工具负责真实业务操作 |
| Tool Calling | `OrderTools`、`KnowledgeTools`、`TicketTools` | 查询订单、检索知识、准备工单草稿 | B | 当前有 5 个工具；未采用关键词路由 |
| ToolContext | `ToolSupport.userId/requestId` | 将服务端身份和幂等键传给工具 | B | userId 不从模型文本或请求体读取 |
| ChatMemory | `AgentModelGateway`、`AiConfig` | 进程内多轮上下文 | C | 必须说明重启丢失，不能描述为持久化会话 |
| 工单状态机 | `TicketStatus`、`TicketServiceImpl` | DRAFT 到 OPEN/PROCESSING 等状态迁移 | B | 模型只能准备 DRAFT，确认接口才转 OPEN |
| 幂等与并发确认 | `TicketServiceImpl`、`TicketMapper.transition`、`schema.sql` | 防止重复创建和重复确认 | B | 真实设计；本次未重新跑并发测试 |
| 审计日志 | `TicketEventMapper`、`ticket_event` | 记录状态转换 | B | 与工单状态更新位于同一事务 |
| Docker Compose | `docker-compose.yml`、`docs/deployment.md` | 声明 MySQL、Redis、Milvus 等依赖 | B | 有部署配置，不代表本次启动成功 |
| JUnit 5/Mockito | `src/test/java` | 单元、Mock MVC 和集成测试定义 | B | 测试代码存在；本次没有执行 |
| 前端静态页 | `src/main/resources/static` | 调用聊天、订单、工单 API | B | 只能说明前端代码存在 |

## 明确未实现或不能冒充项目亮点

| 技术 | 当前结论 |
|---|---|
| RabbitMQ/Kafka | 未出现在 `pom.xml` 或源码中，属于通用面试知识 |
| Elasticsearch | 未出现在 `pom.xml` 或源码中，不能说项目使用 ES |
| JWT/OIDC | 当前是 HTTP Basic 演示认证，不能说项目已使用 JWT/OIDC |
| 持久化 ChatMemory | 当前是进程内窗口，重启会丢失 |
| MySQL-Milvus 分布式事务 | 未实现；重建中途失败可能需要重试 |
| 生产级 HTTPS、密钥托管、监控告警 | 文档提出了建议，但当前不是完整生产实现 |

## 重要不一致

1. `README.md` 和 `AGENTS.md` 将当前工作约定定义为阶段 A，要求不要启动 Docker 或声称测试通过。
2. `docs/development-progress.md`、`docs/test-report.md` 保存了 2026-10-30 的阶段 B 历史测试记录。
3. 因此本审查只确认“代码/测试定义存在”，不把历史报告当作本次执行证据。
4. 简历中的“已验证”“真实联调通过”等词，只有在用户明确发送“开始测试部署”并重新取得证据后才能恢复。

## 面试时的诚实表述

可以说：项目已经实现了基于 Spring AI 的工具调用、Milvus RAG、Redis Lua 限流和事务型工单确认，并为这些能力编写了单元及集成测试。

必须补充：当前阶段尚未进行本次真实环境复测；ChatMemory 是进程内实现；Milvus 和 MySQL 之间没有分布式事务；HTTP Basic 只用于演示。

