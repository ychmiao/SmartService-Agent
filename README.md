# SmartService-Agent

基于 Spring AI 的企业智能客服与工单协同系统，面向在线教育售后场景，同时展示 Java 后端工程能力与 AI Agent/RAG 落地能力。

> 当前处于阶段 A：代码已生成，尚未编译、启动或执行测试。请勿把文档中的目标能力直接写成“已验证”。等待用户发送“开始测试部署”后再进入阶段 B。

## 技术栈与功能

Java 21、Spring Boot 3.5.7、Spring AI 1.1.8、MyBatis、MySQL 8、Spring Security、Redis Lua、Milvus、原生 HTML/CSS/JavaScript。系统支持 HTTP Basic 演示认证、用户级订单隔离、真实 Tool Calling、内存多轮会话、Milvus RAG、工单草稿/确认/状态机、审计和用户级模型限流。

请求链：浏览器 → Security/限流 → Controller → Service → MySQL；聊天请求进入 ChatClient，模型按需调用订单、知识与工单工具；知识工具经 Embedding + Milvus 检索。模型只能创建 DRAFT，正式 OPEN 必须由用户确认接口完成。

## 目录

- `src/main/java`：安全、业务、Agent、RAG、Redis 与 API
- `src/main/resources/static`：可联调前端
- `sql`：表结构和演示数据
- `knowledge`：中文售后知识库
- `src/test`：单元测试和带标签的真实依赖集成测试
- `docs`：架构、设计、API、部署、测试、面试和简历资料

## 环境变量

从 `.env.example` 复制配置（阶段 B 再执行）。应用会可选加载项目根目录的 `.env`，因此可直接从 IntelliJ IDEA 运行主类；操作系统环境变量优先级更高。`AI_API_KEY` 为千问密钥；`AI_BASE_URL` 为 OpenAI 兼容服务根地址；`AI_CHAT_MODEL`/`AI_EMBEDDING_MODEL` 指定模型；`AI_CHAT_PATH`/`AI_EMBEDDING_PATH` 指定兼容路径。`MYSQL_*`、`REDIS_*`、`MILVUS_*` 分别配置依赖；`MILVUS_COLLECTION` 是集合名；`EMBEDDING_DIMENSION` 必须与真实模型输出严格一致；`KNOWLEDGE_DIR` 指向知识文档目录。

## 阶段 B 启动概览

1. 安装 JDK 21、Maven、Docker Desktop（WSL2 后端）。
2. `Copy-Item .env.example .env`，填写真实密码与 API Key。
3. `docker compose up -d`，确认健康检查后初始化知识库。
4. `mvn spring-boot:run`，管理员调用 `POST /api/admin/knowledge/reindex`。
5. 打开 `http://localhost:8080`。演示账号 alice、bob、admin，种子密码为 `password`，仅限本地。

完整步骤见 [部署文档](docs/deployment.md) 和 [测试指南](docs/testing-guide.md)。阶段 A 不执行上述命令。

## 演示流程

Alice 登录并询问 Java 课程无法播放；Agent 查询本人订单、检索播放知识并给建议。Alice 明确要求工单时，模型调用 `prepareTicket` 创建 DRAFT，前端展示确认卡；点击后后端事务性更新为 OPEN 并写审计。Bob 无法读取 Alice 的订单或工单。

## 安全说明

HTTP Basic 仅用于本地演示，凭据每次请求发送，生产必须使用 HTTPS、短期令牌/OIDC、密钥托管和更严格 CSRF/CORS 策略。前端只在页面运行时内存保存密码，不写 localStorage、URL 或日志。API 对无状态 Basic 请求忽略 CSRF，但静态资源与权限边界均显式配置；管理员接口由 URL 与方法权限双重保护。

## 测试

默认 `mvn test` 运行单元测试并排除 `integration` 标签；阶段 B 使用 `mvn -Pintegration test`（并准备真实依赖配置）执行集成套件。当前阶段 B 已完成主要真实依赖、HTTP Agent、RAG、Tool Calling 和工单链路验证；最新明细见 `docs/test-report.md`。

## 代码格式

Java 主代码和测试代码统一使用 Google Java Format。修改后运行 `mvn spotless:apply` 自动格式化，运行 `mvn spotless:check` 可在提交前检查格式。

版本待验证项：Spring Boot 3.5.7 与本机 Maven 解析、Spring AI 1.1.8 的千问兼容路径属性、Milvus 2.4.17 客户端兼容性、`text-embedding-v4` 实际维度。OpenAI 兼容协议参考 [官方 Chat API](https://developers.openai.com/api/reference/resources/chat) 与 [Embedding API](https://developers.openai.com/api/reference/resources/embeddings/methods/create)，供应商差异以千问文档和阶段 B 实测为准。
