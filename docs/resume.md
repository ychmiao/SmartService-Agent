# 简历项目描述（目标稿）

> 只有阶段 B 实际验证并留存结果后，才能把对应条目用于正式简历。

## Java 后端岗位

项目：基于 Spring AI 的企业智能客服与工单协同系统。技术栈：Java 21、Spring Boot、Spring Security、MyBatis、MySQL、Redis、Spring AI、Milvus。

介绍：面向在线教育售后，将订单隔离、工单状态机与 AI 客服整合为分层单体。

- 以唯一索引、业务指纹、条件 UPDATE、乐观版本和事务审计设计工单幂等及并发确认。
- 使用 Spring Security 和 Service 层双重归属校验，阻止水平越权，管理员操作最小授权。
- 使用 Redis Lua 实现用户固定窗口原子限流，提供配额、TTL、429 与 fail-closed 策略。
- 建立统一异常、请求 ID、审计日志和可分层执行的单元/集成测试体系。

## Java AI 应用开发岗位

项目：基于 Spring AI 的企业智能客服与工单协同系统。技术栈：Spring AI ChatClient、Tool Calling、ChatMemory、OpenAI 兼容千问、Milvus RAG、Redis。

介绍：模型按需调用可信业务工具，结合企业知识库回答并准备需人工确认的售后工单。

- 使用 `@Tool`/`ToolContext` 隔离模型参数与服务端身份，ExecutionTrace 记录实际工具结果而非解析模型文本。
- 构建中文知识读取、重叠分块、Embedding、Milvus Top-K/阈值检索和来源引用链路。
- 以内容哈希、稳定 Chunk ID、旧版本删除和维度探针实现可重复、可校验的知识索引。
- 通过用户派生的会话键实现多轮隔离，并用系统提示和用户确认门控制幻觉与高风险操作。
