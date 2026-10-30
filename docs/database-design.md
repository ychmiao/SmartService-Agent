# 数据库设计

`app_user` 存 BCrypt 哈希和角色；`course_order` 以唯一订单号、用户时间索引支持本人订单；`support_ticket` 保存订单归属、状态、幂等键、业务指纹、乐观版本和草稿过期时间；`ticket_event` 为追加式审计；`knowledge_document/knowledge_chunk` 保存内容哈希与 Milvus Chunk ID。

幂等由 `(user_id,idempotency_key)` 唯一索引兜底。相同键先比较 SHA-256 业务指纹，相同则返回原草稿，不同则 409。确认 SQL 同时约束 `id/status/version/expires_at`，并发只有一个线程更新成功；赢家写一条 DRAFT→OPEN 事件，输家读取最新状态并幂等返回。状态更新和事件写入位于同一 `@Transactional`，事件插入失败会使 MySQL 更新回滚。

状态机：DRAFT→OPEN/CANCELLED/EXPIRED；OPEN→PROCESSING/CANCELLED；PROCESSING→RESOLVED/CANCELLED；RESOLVED→CLOSED/PROCESSING；终态不可迁移。金额用 DECIMAL，表均为 InnoDB/utf8mb4，所有不可信值使用 `#{}` 绑定。
