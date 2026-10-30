# API

所有响应为 `{success,data,error,timestamp}`。除静态页和 `/actuator/health` 外均需 HTTP Basic。

- `POST /api/chat`：`conversationId/clientRequestId/message`；返回 `conversationId/answer/draftTicketId/sources`。可能 429、502、503。
- `GET /api/orders`、`GET /api/orders/{orderNo}`：仅本人订单。
- `GET /api/tickets`、`GET /api/tickets/{id}`：仅本人工单。
- `POST /api/tickets/{id}/confirm`：DRAFT→OPEN，重复确认幂等。
- `POST /api/admin/knowledge/reindex`：管理员，重建变化知识。
- `PATCH /api/admin/tickets/{id}/status`：管理员；body `{"status":"PROCESSING","detail":"已受理"}`。
- `GET /actuator/health`：基础健康状态。

错误：400 参数错误，401 未认证，403 越权，404 不存在，409 幂等/状态冲突，429 超限，502 模型故障，503 Redis/Milvus 不可用，500 未分类异常。生产不得返回堆栈。
