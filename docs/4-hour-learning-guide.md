# SmartService-Agent：零基础四小时学习地图

> 本文依据当前源码静态阅读整理。遵守仓库约定：在收到“开始测试部署”前，不启动 Docker、应用或测试，也不把文档中的历史测试记录当作本次验证结果。

## 四小时的目标

四小时后，你应能不看稿子讲清楚：系统解决什么问题；浏览器请求如何走到数据库；AI 如何调用真实业务工具；RAG 怎样从文档变成答案；工单为何先是草稿、如何确认、怎样防止越权和重复提交；Redis 为什么用 Lua；每类测试想证明什么。

不要求背下每行代码。读一个文件时只回答四个问题：**谁调用它？它调用谁？它收什么、产出什么？它负责哪条规则？**

| 时间 | 主题 | 完成标志 |
|---|---|---|
| 0:00–0:25 | 场景、目录、Java/Spring 基本词 | 能画出浏览器 → Controller → Service → Mapper → MySQL |
| 0:25–1:10 | 订单和认证 | 能沿 `GET /api/orders/{orderNo}` 解释用户归属检查 |
| 1:10–2:00 | 工单、事务、幂等、状态机 | 能解释 DRAFT → OPEN 和重复确认 |
| 2:00–2:45 | Agent、工具、记忆 | 能解释模型能做什么、不能做什么，以及 userId 从哪里来 |
| 2:45–3:20 | RAG 和 Redis | 能解释索引/检索与限流 Lua |
| 3:20–4:00 | 前端、配置、测试、面试复述 | 能从页面到数据库完整讲一遍，并指出限制 |

## 先建立一张图

```mermaid
flowchart LR
  B[浏览器 index.html + app.js] --> S[SecurityConfig 认证]
  S --> C[Controller 接收 HTTP]
  C --> V[Service 业务规则]
  V --> M[Mapper SQL]
  M --> DB[(MySQL)]
  C --> A[AgentChatService]
  A --> G[ChatClient / 千问]
  G --> T[Order / Ticket / Knowledge Tools]
  T --> V
  T --> K[KnowledgeService]
  K --> MI[(Milvus)]
  C -.仅聊天.-> R[RateLimitInterceptor → Redis Lua]
```

**术语翻译**：Controller 是 HTTP 入口；DTO 是请求/响应的数据形状；Service 是业务规则；Mapper 是数据库访问；Entity 是表数据在 Java 中的表示；Bean 是 Spring 创建并注入的对象；`@Transactional` 表示同一个 MySQL 事务；`@Tool` 是模型可选择调用的 Java 方法；Embedding 把文字变成向量；Milvus 按语义查向量；RAG 是“先检索资料，再让模型基于资料回答”。

## 按调用链读源码

### 1. 一次普通订单查询

浏览器 `app.js` 的 `orders()` 调 `GET /api/orders`。`SecurityConfig` 校验 Basic 凭据，`DatabaseUserDetailsService` 经 `UserMapper` 查 `app_user`。`CurrentUserProvider` 从认证结果取得可信 `userId`。`OrderController` 把它交给 `OrderService`，`OrderServiceImpl` 调 `OrderMapper`。按订单号查询时，Service 还比较 `order.userId` 与当前用户 ID，禁止访问别人的订单。`ApiResponse` 包装返回值；业务错误由 `GlobalExceptionHandler` 转成 HTTP 错误。

### 2. 一次聊天和工单确认

`app.js` 的 `send()` 生成 `conversationId` 和每次请求独立的 `clientRequestId`，调 `POST /api/chat`。`RateLimitInterceptor` 先用 `RateLimitServiceImpl` 执行 Redis Lua。`ChatController` 获取当前用户 ID 后调用 `AgentChatService`；后者把会话键变成 `userId:conversationId`，开启 `AgentExecutionTrace`。`AgentModelGateway` 调 `ChatClient`，向模型提供系统提示和五个工具。模型若调用 `prepareTicket`，`TicketTools` 从服务端 `ToolContext` 取 userId 和幂等键，`TicketServiceImpl` 验证订单归属并创建 `DRAFT`，同时写 `ticket_event`。Trace 记录真实草稿 ID；页面展示确认卡。点击确认后，`TicketController` 调 `TicketServiceImpl.confirm`，条件 UPDATE 把草稿改为 `OPEN`，并在同一个 MySQL 事务写审计。模型不能直接正式提交。

### 3. 一次知识问答

管理员显式调用 `/api/admin/knowledge/reindex`；`KnowledgeServiceImpl` 读取 `knowledge/*.md`，计算哈希、分块、调用 Embedding，再把向量写进 Milvus，并用 MySQL 记录文件和 chunk ID。聊天时 `KnowledgeTools.searchKnowledge` 调 `KnowledgeService.search`，按 Top-K 和相似度阈值检索，把文本和来源交给模型。MySQL 与 Milvus 不共享一个事务，因此中途失败需重试索引。

## 逐文件地图：项目根目录与资料

| 文件 | 你要记住的一句话 |
|---|---|
| `AGENTS.md` | 仓库工作约定：版本、安全边界、阶段 A 不能测试部署。 |
| `README.md` | 项目说明、目录、环境变量、演示流程；其阶段说明与后续进度文档有冲突，阅读时区分“文字记录”和“本次已验证”。 |
| `pom.xml` | Maven 构建清单：Java 21、Spring Boot 3.5.7、Spring AI 1.1.8，以及 Web、Security、Redis、MyBatis、Milvus、测试依赖和插件。 |
| `docker-compose.yml` | 声明 MySQL、Redis、etcd、MinIO、Milvus 及卷和健康检查；学习阶段只阅读。 |
| `.env.example` | 可复制的配置模板，只放占位符；`.env` 是本机私密配置，不应提交或展示。 |
| `.gitignore` | 告诉 Git 忽略 `.env`、`target/`、IDE 配置、日志等。 |
| `sql/schema.sql` | 建六张表、外键、唯一索引和查询索引。 |
| `sql/seed.sql` | 插入演示用户和订单；演示密码仅用于本地。 |

| 文档文件 | 用途 |
|---|---|
| `docs/architecture.md` | 系统分层、调用链和信任边界。 |
| `docs/agent-design.md` | 工具调用、ToolContext、Trace、会话记忆。 |
| `docs/rag-design.md` | 文档索引、Embedding、Milvus 检索和跨库限制。 |
| `docs/database-design.md` | 表关系、幂等、事务和工单状态机。 |
| `docs/redis-design.md` | 固定窗口限流及故障时拒绝聊天。 |
| `docs/api.md` | HTTP 路径、请求和错误码速查。 |
| `docs/deployment.md` | 阶段 B 的部署操作手册；现在只阅读。 |
| `docs/testing-guide.md` | 测试顺序和覆盖范围。 |
| `docs/test-report.md` | 仓库保存的历史测试报告；不是本次测试证据。 |
| `docs/development-progress.md` | 历史阶段与已记录进度；与 README 开头状态不一致。 |
| `docs/interview.md` | 30 道项目面试题；最后 40 分钟用来复述。 |
| `docs/resume.md` | 项目的简历描述草稿。 |
| `docs/4-hour-learning-guide.md` | 本学习地图。 |

### 知识库：这些是业务资料，不是 Java 代码

| 文件 | 回答什么问题 |
|---|---|
| `knowledge/account-faq.md` | 登录、账号归属和账号找回。 |
| `knowledge/course-validity.md` | 课程有效期。 |
| `knowledge/order-faq.md` | 购买、订单同步、取消订单。 |
| `knowledge/payment-faq.md` | 支付失败、重复扣款。 |
| `knowledge/playback-faq.md` | 黑屏、卡顿、错误码和播放工单。 |
| `knowledge/refund-policy.md` | 退款条件和到账时间。 |
| `knowledge/technical-support.md` | 技术工单需要提供的信息。 |
| `knowledge/ticket-policy.md` | 草稿、确认、过期和处理流程。 |

### 脚本：是操作入口，不是业务规则

| 文件 | 用途 |
|---|---|
| `scripts/start.ps1` | 启动 Compose 依赖。 |
| `scripts/stop.ps1` | 停止 Compose 依赖。 |
| `scripts/init-knowledge.ps1` | 用管理员身份请求知识库重建。 |
| `scripts/smoke-test.ps1` | 发健康、订单、聊天等简单请求。 |
| `scripts/test.ps1` | 执行默认 Maven 单元测试。 |

## 逐文件地图：主代码

包名统一以 `src/main/java/com/example/smartservice/` 开头。下面的文件名均相对于这个目录。

| 文件 | 作用 / 最重要的阅读点 |
|---|---|
| `SmartServiceApplication.java` | `main` 启动 Spring；`@MapperScan` 扫描数据库接口。 |
| `common/ApiResponse.java` | 所有 API 的统一外壳：成功、数据、错误、时间。 |
| `common/TicketStatus.java` | 工单状态枚举和合法迁移表。 |
| `config/AiConfig.java` | 创建 ChatClient 和最多 20 条的进程内记忆。 |
| `config/KnowledgeProperties.java` | 把 `application.yml` 的知识库参数绑定成对象。 |
| `config/MilvusConfig.java` | 注释说明向量库由 Spring AI Starter 自动配置；类本身无额外逻辑。 |
| `config/RateLimitInterceptor.java` | 聊天请求进入 Controller 前检查配额，超限给 429。 |
| `config/RedisConfig.java` | 从资源文件加载 Redis Lua 脚本。 |
| `config/RequestIdFilter.java` | 给请求生成/清洗 ID，写入响应和日志上下文。 |
| `config/SecurityConfig.java` | HTTP Basic、公开路径、管理员路径、401/403 响应。 |
| `config/WebConfig.java` | 只给 `/api/chat` 注册限流拦截器。 |
| `controller/AdminController.java` | 管理员重建知识库、修改工单状态。 |
| `controller/ChatController.java` | 聊天 HTTP 入口，把认证用户 ID 交给 Agent。 |
| `controller/OrderController.java` | 本人订单列表和详情入口。 |
| `controller/TicketController.java` | 本人工单列表、详情、确认入口。 |
| `dto/request/ChatRequest.java` | 会话 ID、请求 ID、消息，以及长度校验。 |
| `dto/request/PrepareTicketRequest.java` | 创建草稿需要的订单号、类型、描述、幂等键。 |
| `dto/request/UpdateTicketStatusRequest.java` | 管理员状态修改的请求形状。 |
| `dto/response/ChatResponse.java` | 聊天答案、真实草稿 ID 和资料来源。 |
| `dto/response/KnowledgeSearchResult.java` | 检索文本与来源；空结果有明确文案。 |
| `dto/response/RateLimitResult.java` | 是否允许、剩余额度、重试秒数。 |
| `dto/response/ReindexResult.java` | 本次索引变化的文件数、块数、版本。 |
| `entity/AppUser.java` | `app_user` 的 Java 数据形状。 |
| `entity/CourseOrder.java` | `course_order` 的 Java 数据形状；金额用 BigDecimal。 |
| `entity/KnowledgeDocumentRecord.java` | MySQL 中一个知识文件的索引清单。 |
| `entity/SupportTicket.java` | 工单主表数据，含状态、版本、过期时间和幂等字段。 |
| `entity/TicketEvent.java` | 工单状态变化的追加式审计记录。 |
| `exception/BusinessException.java` | 带业务错误码和 HTTP 状态的异常。 |
| `exception/GlobalExceptionHandler.java` | 把校验、业务和未知异常转成统一响应。 |
| `mapper/UserMapper.java` | 按用户名查用户，供认证使用。 |
| `mapper/OrderMapper.java` | 查询订单列表、订单号、数据库 ID。 |
| `mapper/TicketMapper.java` | 工单读写、幂等查询、带版本条件的状态更新。 |
| `mapper/TicketEventMapper.java` | 写入和查询工单审计。 |
| `mapper/KnowledgeDocumentMapper.java` | 管理知识文件哈希和 chunk ID 清单。 |
| `security/AuthenticatedUser.java` | 当前登录用户的简化数据。 |
| `security/CurrentUserProvider.java` | 从 Spring Security 上下文取可信身份。 |
| `security/DatabaseUserDetailsService.java` | 用 MySQL 用户和 BCrypt 哈希完成 Basic 认证。 |
| `service/OrderService.java` | 订单业务能力的接口。 |
| `service/TicketService.java` | 工单草稿、确认、查询、状态更新的接口。 |
| `service/KnowledgeService.java` | 搜索和重建知识库的接口。 |
| `service/RateLimitService.java` | 获取一次聊天额度的接口。 |
| `service/impl/OrderServiceImpl.java` | 查订单后再次验证 `userId`，防水平越权。 |
| `service/impl/TicketServiceImpl.java` | 最重要的业务文件：草稿、幂等、确认、条件更新、审计事务。 |
| `service/impl/KnowledgeServiceImpl.java` | 最重要的 RAG 文件：读文档、哈希、分块、写向量、相似检索。 |
| `service/impl/RateLimitServiceImpl.java` | 生成用户/时间窗 Redis Key，执行 Lua，故障时返回 503。 |
| `agent/AgentChatService.java` | 拼安全会话键，开启/结束执行 Trace，处理模型异常。 |
| `agent/AgentExecutionTrace.java` | 记录真正执行过的工具、草稿 ID 和来源；用 ThreadLocal 绑定同步请求。 |
| `agent/AgentModelGateway.java` | 向 ChatClient 提供系统提示、用户消息、工具和服务端 ToolContext。 |
| `agent/AgentSystemPrompt.java` | 模型行为规则：中文、真实查询、知识来源、草稿确认等。 |
| `agent/tools/ToolSupport.java` | 从可信 ToolContext 读取 userId 和请求幂等键。 |
| `agent/tools/OrderTools.java` | `listMyOrders`、`queryOrder`；调用订单 Service。 |
| `agent/tools/KnowledgeTools.java` | `searchKnowledge`；调用知识 Service 并记录来源。 |
| `agent/tools/TicketTools.java` | `prepareTicket`、`queryTicketStatus`；调用工单 Service。 |

## 逐文件地图：资源、前端和测试

| 文件 | 作用 |
|---|---|
| `src/main/resources/application.yml` | 端口、MySQL、Redis、AI 模型、Milvus、分块/阈值等默认配置；可由环境变量覆盖。 |
| `src/main/resources/redis/rate-limit.lua` | 原子执行 `INCR`、首次 `EXPIRE`、计算剩余额度。 |
| `src/main/resources/static/index.html` | 登录、聊天、订单、工单的页面骨架。 |
| `src/main/resources/static/js/app.js` | 页面交互、Basic 请求、会话 ID、草稿确认、HTML 转义。 |
| `src/main/resources/static/css/style.css` | 页面排版、组件颜色和移动端样式。 |
| `src/test/resources/application-integration.yml` | 真实依赖集成测试的 MySQL/Redis 配置覆盖。 |

| 测试文件（`src/test/java/com/example/smartservice/` 下） | 想证明什么；这里是测试意图，不表示本次已执行 |
|---|---|
| `agent/AgentChatServiceTest.java` | 会话键、响应字段、模型失败的受控错误。 |
| `agent/AgentExecutionTraceTest.java` | 草稿 ID 来自实际工具执行，来源去重。 |
| `agent/AgentToolsTest.java` | 工具使用可信用户 ID、拒绝错误参数。 |
| `agent/ChatMemoryIsolationTest.java` | 多轮记忆和跨用户会话隔离。 |
| `common/TicketStatusTest.java` | 合法状态路径与终态禁止重开。 |
| `controller/ApiContractTest.java` | 前端字段及 API 路径约定。 |
| `controller/SecurityContractTest.java` | 未登录 401、普通用户访问管理员 API 403。 |
| `service/OrderServiceImplTest.java` | 本人订单、跨用户拒绝、不存在订单。 |
| `service/TicketServiceImplTest.java` | 草稿校验、幂等、确认、并发竞争、过期、状态机和归属。 |
| `service/KnowledgeServiceImplTest.java` | 检索命中/空/异常及重叠分块。 |
| `service/RateLimitServiceImplTest.java` | 额度解析、拒绝、Redis 故障。 |
| `integration/MySqlTicketTransactionIT.java` | 真实 MySQL 连接、草稿确认和审计。 |
| `integration/RedisLuaRateLimitIT.java` | 真实 Redis 阈值、隔离、并发、过期。 |
| `integration/AiMilvusIT.java` | 真实 Embedding 维度、索引幂等、播放知识召回。 |

## 你必须能复述的六个关键设计

1. **身份从哪里来**：`userId` 由数据库认证后的 Principal 得到，不从浏览器或模型文本里取；订单/工单 Service 再核对归属。
2. **工单为何两步走**：Agent 只创建 `DRAFT`；用户点击确认后独立接口才转 `OPEN`。这给真实业务写操作加了人工确认。
3. **为何能防重复**：`userId + idempotencyKey` 的唯一索引防重复插入；业务指纹防止同一键绑定不同内容；确认使用状态和版本条件更新。
4. **RAG 的数据路径**：Markdown → 分块 → Embedding → Milvus；提问 → 相似检索 → 带来源文本 → 模型答案。
5. **Redis Lua 为何必要**：计数加一和首次设置过期时间在一个脚本里执行，防止分两条命令时出现竞态或无过期时间的键。
6. **本系统的边界**：Basic 认证用于本地演示；记忆保存在进程里、重启会丢；MySQL/Milvus 无跨库事务；同步 ThreadLocal Trace 不适合直接改成异步链路。`TicketServiceImpl.updateStatus` 目前未在 Service 内再次检查管理员角色，管理员权限主要由 URL 与 Controller 的 `@PreAuthorize` 保护；若未来增加其他调用入口，应补 Service 层角色校验。

## 四小时末尾的自测

闭上文件，用自己的话回答：

1. Alice 请求 Bob 的订单号，代码在哪一层拒绝？为什么不能只信前端？
2. 模型说“工单已提交”，但只生成了 DRAFT，页面以什么为准？
3. 用户双击“确认工单”，为何不会写两条 DRAFT→OPEN 审计？
4. 只改一份知识文档，重建索引时哪些文件会跳过？Milvus 写失败后怎么办？
5. Redis 不可用时，聊天和普通订单查询分别会怎样？
6. `conversationId` 和 `clientRequestId` 各解决什么问题？

能独立画出三条调用链，并答对这六题，就掌握了项目最有价值的部分。

## 工作区里另外出现的文件

根目录的 `.env` 是本机运行配置，可能含密钥，只需知道它给 `application.yml` 提供变量，不要复制内容到笔记或提交。`.idea/` 是 IntelliJ 的本机项目、数据库连接和缓存配置；`.claude/settings.local.json` 是本机工具设置。它们都不是请求处理链上的业务文件。

`杨昌和_Java.pdf`、`output/pdf/` 中的五份 PDF，以及 `tmp/pdfs/` 中的 `.py` 脚本和 `.png` 图片，是简历排版的输入、输出与中间稿，不参与 Java 应用的构建或运行。四小时学习项目时只需辨别它们的用途，不必逐页或逐行研读；不要把这些未跟踪文件误认为应用源码。
