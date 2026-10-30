# 项目面试题（30 题）

每题均给出精炼参考答案、源码入口和可继续追问的方向。

1. **Agent 与普通 ChatBot 有何区别？** Agent 能让模型在约束下选择工具并影响业务；ChatBot 通常只生成文本。本项目正式提交仍由确定性接口完成。源码：`agent/AgentChatService.java`。追问：哪些动作必须 human-in-the-loop？
2. **Spring AI Tool Calling 原理？** ChatClient 把工具 schema 给模型，模型返回结构化调用，框架执行 Java 方法并把结果回送模型。源码：`agent/tools`。追问：工具循环如何终止？
3. **为何使用 ToolContext？** 身份和幂等键不让模型生成或看到，避免越权和提示注入。源码：`ToolSupport.java`。追问：如何做多租户？
4. **如何证明工具真的执行？** ThreadLocal Trace 在工具方法中记录草稿 ID、来源和工具名，响应不解析自然语言。源码：`AgentExecutionTrace.java`。追问：异步/响应式如何替代 ThreadLocal？
5. **ChatMemory 做什么？** 保存有限窗口消息，每次把历史注入提示；键由服务端拼接 userId。源码：`AiConfig.java`。追问：持久化和完整历史的区别？
6. **如何隔离跨用户会话？** 同一客户端 conversationId 被转换为 `userId:conversationId`。源码：`AgentChatService.java`。追问：ID 可枚举是否危险？
7. **如何降低幻觉？** 优先工具真实查询、RAG、来源、明确空结果，并禁止声称未执行操作。源码：`AgentSystemPrompt.java`。追问：如何评测幻觉率？
8. **Prompt Injection 怎么处理？** 系统提示声明知识是数据，身份不进提示，关键权限在 Java Service 再校验。源码：Prompt 与 Service。追问：工具输出也可能注入怎么办？
9. **RAG 流程？** 读取、清洗、分块、Embedding、Milvus 写入、相似搜索、来源拼装。源码：`KnowledgeServiceImpl.java`。追问：召回与重排如何评测？
10. **Embedding 的作用？** 把文本映射到向量空间，用语义距离查相近内容。源码：`KnowledgeServiceImpl.validateDimension`。追问：维度越大一定更好吗？
11. **为何 Milvus？** 面向向量的索引、过滤和规模扩展能力，Spring AI 有统一 VectorStore 接口。源码：`application.yml`。追问：何时选 pgvector？
12. **为何检查向量维度？** Collection schema 与模型输出不一致会写入失败或产生错误语义。源码：`validateDimension`。追问：换模型如何迁移？
13. **重复索引如何避免？** 文件内容哈希跳过未变化版本，稳定 ID 和 MySQL 清单删除旧 Chunk。源码：知识 Mapper/Service。追问：跨库失败如何补偿？
14. **为何分块有重叠？** 减少语义跨边界丢失，但会增加存储和相似重复。源码：`chunk`。追问：按 Token/标题分块有何优势？
15. **Top-K 与阈值如何取舍？** K 控制候选数，阈值过滤弱相关；需用业务问答集调参。源码：`KnowledgeProperties`。追问：无结果如何回答？
16. **为什么 Redis 限流？** 多实例共享计数，保护模型配额和成本。源码：`RateLimitServiceImpl`。追问：网关限流与应用限流差异？
17. **Lua 为什么原子？** Redis 在单线程事件循环中把脚本作为一个命令执行，中间不会被其他命令插入。源码：`rate-limit.lua`。追问：长脚本风险？
18. **为何 INCR/EXPIRE 放同一脚本？** 分开执行在进程崩溃时可能产生永久 key。源码：Lua。追问：如何做滑动窗口？
19. **Redis 故障策略？** 聊天 fail-closed 返回 503，防止失控调用模型；普通业务仍可用。源码：限流实现。追问：高可用时如何降级？
20. **MySQL 幂等如何设计？** 用户+幂等键唯一索引、业务指纹、重复键捕获和事务。源码：schema/TicketService。追问：幂等键保存多久？
21. **相同幂等键不同参数怎么办？** 指纹不一致返回 409，不能把旧结果错误复用。源码：`sameOrConflict`。追问：指纹字段如何规范化？
22. **并发确认如何处理？** UPDATE 同时匹配 id、DRAFT、version、未过期，只有一个成功；输家读取赢家状态。源码：`TicketMapper.transition`。追问：悲观锁方案？
23. **@Transactional 原理？** Spring AOP 代理在方法边界开启/提交/回滚连接事务；运行时异常默认回滚。源码：TicketService。追问：同类自调用为何失效？
24. **为何审计与状态更新同事务？** 防止状态变化但无证据；审计失败必须回滚状态。源码：TicketService。追问：审计写消息队列呢？
25. **工单状态机价值？** 集中表达允许转换，避免 Controller 任意改状态。源码：`TicketStatus.java`。追问：如何支持撤销和重开？
26. **如何防水平越权？** userId 来自 Principal，Service 查询后再次比较归属，不接收客户端 userId。源码：CurrentUser/OrderService/TicketService。追问：SQL 直接带 userId 是否更好？
27. **HTTP Basic 的限制？** 每次发送可逆凭据，必须 HTTPS；缺乏令牌撤销和现代 SSO 能力，仅适合本地演示。源码：SecurityConfig/README。追问：迁移 JWT/OIDC？
28. **CSRF 为什么对 `/api/**` 忽略？** 当前 API 是无状态 Basic、无 Cookie 会话；这是明确的演示权衡，生产应采用 Token/同源策略。源码：SecurityConfig。追问：Basic 仍有哪些浏览器风险？
29. **统一异常有什么好处？** 稳定错误契约和状态码，日志保留堆栈，前端不泄露内部信息。源码：GlobalExceptionHandler。追问：如何关联分布式 Trace？
30. **如何区分单元与集成测试？** Mockito 验证分支与交互，`integration` 标签连接真实 MySQL/Redis/Milvus/模型验证协议和事务。源码：`src/test`。追问：如何设计并发测试屏障？
