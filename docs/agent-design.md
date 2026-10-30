# Agent 设计

`AgentChatService` 使用 Spring AI 1.1.8 `ChatClient`。每次请求注册 `OrderTools`、`KnowledgeTools`、`TicketTools`，由模型真实选择工具；未写关键词路由。`ToolContext` 只携带后端可信 userId 和 clientRequestId，不进入模型提示。工具校验参数并调用 Service，不接触 Mapper。

五个工具：`listMyOrders`、`queryOrder`、`searchKnowledge`、`prepareTicket`、`queryTicketStatus`。系统提示强制中文、真实查询、知识检索、订单选择、草稿确认与数据隔离。ThreadLocal ExecutionTrace 只记录当前同步调用中实际执行的工具、真实草稿 ID 与来源，响应绝不从模型文本猜测。

`MessageWindowChatMemory` 限 20 条，conversation key=`userId:客户端会话ID`，因此同名会话跨用户隔离。第一版重启丢失记忆，且不作为完整审计历史。模型/工具异常转换为受控错误，不向模型或前端暴露堆栈。
