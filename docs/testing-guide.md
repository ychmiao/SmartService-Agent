# 阶段 B 测试指南

先做 `mvn -DskipTests compile`，修复依赖/API 兼容；再执行 `mvn test` 单元测试。集成测试需真实环境和 `integration` Profile，运行 `mvn test -Dgroups=integration`。不得把 Mockito 结果称作真实集成验证。

推荐顺序：JDK/Maven → MySQL schema/种子与 Mapper → 基础启动/健康 → Security/订单隔离 → Redis Lua（20/21 次、TTL、并发、跨用户、故障）→ Milvus → Embedding 维度/重复索引/RAG → 千问聊天 → Tool Calling 与恶意参数 → 草稿/重复创建/并发确认/审计回滚 → 前端契约 → 全套回归。

覆盖矩阵：订单成功/越权/不存在在 `OrderServiceImplTest`；工具正常/参数/可信上下文在 `AgentToolsTest`；RAG 命中/空/异常/分块在 `KnowledgeServiceImplTest`；草稿、幂等冲突、确认、竞争、过期、状态机、隔离在 `TicketServiceImplTest`；Lua 结果、阈值、故障、用户键在 `RateLimitServiceImplTest`；前端契约在 `ApiContractTest`；真实依赖分别在三个 `*IT`。多轮记忆、AI 超时、并发 Lua、审计回滚需要在阶段 B 扩充为真实集成场景并记录证据。
