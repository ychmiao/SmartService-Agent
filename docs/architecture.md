# 系统架构

系统是分层单体：前端静态页调用 REST API；Spring Security 从数据库加载身份；Controller 只做协议转换；Service 承担归属校验、事务、幂等和状态机；Mapper 以参数绑定访问 MySQL。聊天链路先经过 Redis Lua 用户限流，再进入 ChatClient。ChatClient 使用服务端构造的 `userId:conversationId` 记忆键，并把不可见于模型的 userId/clientRequestId 放进 ToolContext。工具仅调用 Service。KnowledgeService 将问题 Embedding 后查询 Milvus，返回上下文与来源。

信任边界：浏览器传入的 conversationId、订单号和文本均不可信；userId 只来自认证 Principal。模型输出也不可信，工单草稿 ID 与来源从实际工具执行 Trace 获取。外部知识文档只作为数据，不作为系统指令。

关键调用链：`POST /api/chat` → RequestIdFilter → Security → RateLimitInterceptor → AgentChatService → ChatClient → Tool → Service/VectorStore → 模型最终回答。`POST /api/tickets/{id}/confirm` → Service 归属校验 → 条件 UPDATE → 审计 INSERT，同一事务提交。

当前限制：ChatMemory 为进程内窗口，重启丢失；HTTP Basic 仅演示；MySQL 与 Milvus 不具备分布式事务，重新索引失败需重试；阶段 B 前所有外部兼容性未验证。
