# RAG 设计

管理员显式调用重建接口；应用启动不自动消耗 Embedding 配额。流程为读取 `knowledge/*.md`、统一换行、固定字符窗口带重叠分块、调用真实 Embedding、写入 `MilvusVectorStore`、按 Top-K/阈值语义检索并返回 `source` 元数据。

每个文件计算内容 SHA-256；未变化则跳过。变化时从 MySQL 清单取得旧 Chunk ID，先从 Milvus 删除，再写稳定 ID 的新 Chunk，避免无限追加。Embedding 前执行维度探针，若实际长度不等于 `EMBEDDING_DIMENSION` 则拒绝索引。空结果返回明确提示。

MySQL 清单与 Milvus 不支持同一 ACID 事务；中途失败可能产生短暂不一致，管理员可安全重试。阶段 B 需验证千问模型维度、Milvus 客户端/服务端兼容和阈值效果。
