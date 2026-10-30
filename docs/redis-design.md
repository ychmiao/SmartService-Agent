# Redis 限流设计

固定窗口键为 `rate:chat:{userId}:{epoch/window}`。Lua 在 Redis 单线程执行 `INCR`，首次计数同时 `EXPIRE`，并返回 allowed、remaining、ttl，避免 Java 分离 INCR/EXPIRE 的竞态。默认 60 秒 20 次，仅拦截 `/api/chat`。

不同用户通过哈希标签 userId 隔离；429 带 `Retry-After` 和剩余额度头。Redis 异常采用 fail-closed：返回 503，避免限流失效导致模型费用失控。其代价是 Redis 故障时聊天不可用，订单/工单查询仍可用。
