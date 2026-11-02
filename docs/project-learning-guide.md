# SmartService-Agent 项目学习指南

## 使用方式

每章先读概念，再顺着真实源码走一遍，最后完成验收。所有路径均相对于项目根目录。

## 第一章：整体架构

- 学习目标：能说明系统解决的业务问题，并画出从浏览器到数据库/向量库的链路。
- 基础知识：分层单体、REST、认证、服务层和外部依赖。
- 通俗解释：前端只提需求，Controller 接协议，Service 做业务判断，Mapper 访问 MySQL，Agent 通过工具调用真实业务。
- 业务例子：用户询问播放问题，系统先限流，再让模型选择订单工具和知识工具。
- 项目源码：`README.md`、`docs/architecture.md`、`ChatController`、`AgentChatService`。
- 关键代码：`POST /api/chat` → `AgentChatService.chat` → `AgentModelGateway.execute`。
- 面试问题：为什么工具不能直接访问 Mapper？答案是权限和业务规则必须集中在 Service。
- 课后练习：画聊天、订单查询、工单确认三条时序图。
- 验收标准：不看资料，能在 2 分钟讲清六层调用关系。

## 第二章：Spring Boot 分层架构

- 学习目标：理解启动类、Bean、Controller、Service、Mapper 的职责。
- 基础知识：组件扫描、依赖注入、接口与实现。
- 通俗解释：Spring 像一个对象工厂，启动时把控制器、服务和配置组装起来。
- 业务例子：`ChatController` 不解析订单权限，只把认证用户 ID 交给 `AgentChatService`。
- 项目源码：`SmartServiceApplication`、`controller/*`、`service/*`。
- 关键代码：`@MapperScan` 注册 MyBatis Mapper；`@Service` 注册业务 Bean。
- 面试问题：为什么 Controller 不直接写 SQL？答案是避免协议层绕过统一授权和事务。
- 课后练习：为每个 Controller 找到对应的 Service。
- 验收标准：能说明每层的输入、输出和禁止承担的职责。

## 第三章：MySQL 与 MyBatis

- 学习目标：能解释表结构、索引、参数绑定和 Mapper 查询。
- 基础知识：主键、外键、唯一索引、`#{}` 参数绑定。
- 通俗解释：Mapper 是 Java 方法和 SQL 之间的翻译层。
- 业务例子：`TicketMapper.findByIdempotencyKey` 根据用户和幂等键找旧草稿。
- 项目源码：`sql/schema.sql`、`OrderMapper`、`TicketMapper`、`TicketEventMapper`。
- 关键代码：`uk_ticket_user_idempotency` 防重复；`transition` 同时检查状态和版本。
- 面试问题：为什么所有不可信值使用 `#{}`？防止 SQL 拼接注入。
- 课后练习：解释五张业务表的关系。
- 验收标准：能写出订单越权查询和工单条件更新的 SQL 思路。

## 第四章：Spring Security

- 学习目标：理解认证、授权、SecurityContext 和服务层二次校验。
- 基础知识：过滤器链、Principal、角色、BCrypt、无状态会话。
- 通俗解释：Security 先判断“你是谁”，业务 Service 再判断“你能看哪条数据”。
- 业务例子：Bob 查询 Alice 订单时，`OrderServiceImpl` 再次比较 userId 并返回 403。
- 项目源码：`SecurityConfig`、`DatabaseUserDetailsService`、`CurrentUserProvider`。
- 关键代码：`requireCurrentUser` 只从认证 Principal 取 ID。
- 面试问题：为什么不能只依赖前端传 userId？因为请求体是不可信输入。
- 课后练习：说明匿名、普通用户、管理员三种访问结果。
- 验收标准：能讲清认证与对象级授权的区别。

## 第五章：Spring AI 与 ChatClient

- 学习目标：能解释 ChatClient 如何组织提示词、消息、工具和记忆。
- 基础知识：ChatModel、ChatClient、系统提示、用户消息。
- 通俗解释：ChatClient 是调用大模型的编排入口，不是业务数据库服务。
- 业务例子：用户问播放故障时，模型根据系统提示决定查询知识。
- 项目源码：`AgentModelGateway.execute`、`AgentSystemPrompt.TEXT`、`AiConfig`。
- 关键代码：`.system(...).user(...).tools(...).toolContext(...).advisors(...)`。
- 面试问题：模型输出为什么不能直接当作工单结果？因为输出是不可信文本。
- 课后练习：逐行复述 `execute` 方法。
- 验收标准：能说明模型和后端工具的责任边界。

## 第六章：Agent Tool Calling

- 学习目标：理解模型选择工具、后端执行工具、结果回传和最终回答。
- 基础知识：工具名称、参数 Schema、工具结果、循环调用。
- 通俗解释：模型负责决定“需要什么信息”，Java 工具负责真正查数据或写草稿。
- 业务例子：订单不明确时先 `listMyOrders`，订单确定后再 `queryOrder`。
- 项目源码：`OrderTools`、`KnowledgeTools`、`TicketTools`。
- 关键代码：五个 `@Tool` 方法和 `AgentModelGateway.execute`。
- 面试问题：如何避免模型越权？工具从 `ToolContext` 取身份，Service 再校验归属。
- 课后练习：画一次多工具调用时序图。
- 验收标准：能解释一次工具调用从模型到数据库再返回模型的完整过程。

## 第七章：ToolContext 与权限隔离

- 学习目标：理解可信上下文和不可信模型参数的区别。
- 基础知识：认证上下文、请求 ID、服务端派生参数。
- 通俗解释：模型可以提供订单号，但不能提供 userId；userId 由后端注入。
- 业务例子：`ToolSupport.userId` 从 `ToolContext` 读取认证用户编号。
- 项目源码：`ToolSupport`、`CurrentUserProvider`、`OrderTools`、`TicketTools`。
- 关键代码：`Map.of(ToolSupport.USER_ID, userId, ...)`。
- 面试问题：Prompt Injection 能否改变 userId？不能，身份不在可控提示文本中。
- 课后练习：列出所有来自模型的参数和所有来自服务端的参数。
- 验收标准：能说明为什么工具不能信任模型自报身份。

## 第八章：ChatMemory

- 学习目标：理解会话键、窗口记忆和跨用户隔离。
- 基础知识：conversation ID、消息窗口、上下文长度。
- 通俗解释：记忆让模型知道上一轮说了什么，但它不是数据库审计记录。
- 业务例子：会话键是 `userId:clientConversationId`，Alice 和 Bob 同名会话也隔离。
- 项目源码：`AgentChatService.conversationKey`、`AgentModelGateway`、`AiConfig`。
- 关键代码：`ChatMemory.CONVERSATION_ID` 和最大 20 条消息配置。
- 面试问题：重启后会怎样？当前进程内记忆会丢失。
- 课后练习：设计 Redis 持久化 ChatMemory 的改造方案。
- 验收标准：能说清会话隔离和持久化的差别。

## 第九章：RAG 完整流程

- 学习目标：能从知识文件讲到检索结果和来源引用。
- 基础知识：文档、分块、Embedding、向量检索、Top-K、阈值。
- 通俗解释：先把资料切小并变成向量，提问时找语义最接近的片段。
- 业务例子：播放故障检索 `playback-faq.md`，返回上下文和 source。
- 项目源码：`KnowledgeServiceImpl.search/reindex`、`KnowledgeTools`。
- 关键代码：`similaritySearch(SearchRequest.builder()...)`。
- 面试问题：检索为空怎么办？返回明确空结果，不伪造知识。
- 课后练习：画知识入库和问题检索两条数据流。
- 验收标准：能解释 RAG 如何降低模型凭空编造。

## 第十章：Embedding

- 学习目标：理解文本向量、维度和相似度输入。
- 基础知识：Embedding、向量维度、余弦相似度。
- 通俗解释：把文字转换成一串数字，语义相近的文字在向量空间更接近。
- 业务例子：知识文件和用户问题使用同一 Embedding 配置。
- 项目源码：`EmbeddingModel`、`KnowledgeServiceImpl.validateDimension`、`application.yml`。
- 关键代码：`embedding.embed("dimension probe").length`。
- 面试问题：维度不一致会怎样？索引前直接拒绝，避免写入不可用向量。
- 课后练习：解释为什么更换 Embedding 模型可能需要重建索引。
- 验收标准：能说明维度探针的目的。

## 第十一章：Milvus

- 学习目标：理解 Collection、向量索引、距离度量和当前配置。
- 基础知识：向量数据库、Collection、IVF_FLAT、COSINE。
- 通俗解释：Milvus 专门存和搜向量，MySQL 保存文档清单与 Chunk ID。
- 业务例子：`KnowledgeServiceImpl` 将稳定 chunk ID 写入 Milvus，并在 MySQL 留映射。
- 项目源码：`MilvusConfig`、`application.yml`、`KnowledgeDocumentMapper`。
- 关键代码：`store.add(docs)`、`store.delete(ids)`。
- 面试问题：为什么还需要 MySQL？为了记录源文件、哈希、版本和可删除的 chunk。
- 课后练习：说明内容变化时的删除和重建顺序。
- 验收标准：能指出 MySQL 与 Milvus 不具备同一 ACID 事务。

## 第十二章：Redis Lua 限流

- 学习目标：能解释固定窗口、原子性、TTL 和 fail-closed。
- 基础知识：INCR、EXPIRE、Lua 单线程执行、429。
- 通俗解释：一次脚本把计数和过期时间绑在一起，避免 Java 分两次操作产生竞态。
- 业务例子：默认每个用户 60 秒 20 次聊天请求。
- 项目源码：`rate-limit.lua`、`RateLimitServiceImpl`、`RateLimitInterceptor`。
- 关键代码：首次 `INCR` 后设置 `EXPIRE`，返回 allowed/remaining/ttl。
- 面试问题：Redis 挂了怎么办？当前策略是聊天 fail-closed 返回 503。
- 课后练习：比较固定窗口和滑动窗口。
- 验收标准：能说明 21 次请求为什么被拒绝，以及 TTL 如何计算。

## 第十三章：工单状态机

- 学习目标：掌握 DRAFT、OPEN、PROCESSING、RESOLVED、CLOSED 等状态迁移。
- 基础知识：状态机、合法迁移、终态。
- 通俗解释：工单不是随便改字符串，而是只能沿允许的路线变化。
- 业务例子：Agent 只能准备 DRAFT，用户确认后才变 OPEN。
- 项目源码：`TicketStatus.canTransitionTo`、`TicketServiceImpl`。
- 关键代码：`confirm` 只接受未过期 DRAFT。
- 面试问题：为什么要 DRAFT？给用户一个人工确认门，降低误提交风险。
- 课后练习：写出所有合法状态迁移。
- 验收标准：能解释非法迁移为什么返回 409。

## 第十四章：MySQL 事务与幂等

- 学习目标：理解重复创建、重复确认、并发确认和审计一致性。
- 基础知识：唯一索引、业务指纹、乐观锁、事务。
- 通俗解释：幂等让同一个请求重复到达时结果不变；事务保证状态和事件一起成功或失败。
- 业务例子：相同 userId 和 idempotencyKey 返回原草稿；不同内容返回冲突。
- 项目源码：`TicketServiceImpl.prepareDraft/confirm`、`TicketMapper.transition`、`schema.sql`。
- 关键代码：条件 UPDATE 检查 id、status、version、expires_at。
- 面试问题：两个确认同时到达怎么办？只有一个条件更新成功，另一个读取最新状态。
- 课后练习：解释审计插入失败时为什么状态更新会回滚。
- 验收标准：能用数据库层面解释“只成功一次”。

## 第十五章：异常处理和日志

- 学习目标：理解统一错误响应、请求 ID、受控异常和日志边界。
- 基础知识：业务异常、HTTP 状态码、MDC、全局异常处理。
- 通俗解释：前端拿稳定错误码，日志保留 requestId 便于排查，堆栈不直接返回给用户。
- 业务例子：模型失败转成 502，Redis/Milvus 不可用转成 503。
- 项目源码：`GlobalExceptionHandler`、`BusinessException`、`RequestIdFilter`。
- 关键代码：`ApiResponse.error` 和 MDC 中的 requestId。
- 面试问题：为什么不能把异常堆栈返回前端？会泄露内部结构和敏感信息。
- 课后练习：给 400/401/403/409/502/503 分别举项目例子。
- 验收标准：能根据故障选择合理状态码。

## 第十六章：Docker 部署

- 学习目标：理解 Compose 服务、网络、健康检查和配置注入。
- 基础知识：镜像、容器、Volume、服务名 DNS、环境变量。
- 通俗解释：Compose 把应用依赖的 MySQL、Redis、Milvus 等放进可复现环境。
- 业务例子：应用通过 `MYSQL_HOST`、`REDIS_HOST`、`MILVUS_HOST` 连接依赖。
- 项目源码：`docker-compose.yml`、`docs/deployment.md`、`.env.example`。
- 关键代码：`application.yml` 的环境变量占位符。
- 面试问题：本项目是否已部署验证？当前阶段不能这样声称。
- 课后练习：解释健康检查和启动顺序的作用。
- 验收标准：能说明部署前必须准备哪些真实配置，但不泄露密钥。

