# Repository working agreement

- Java 21, Spring Boot 3.5.x, Spring AI 1.1.8 only.
- Never commit credentials. External integrations remain real and configurable; do not replace them with fake production implementations.
- Controllers delegate to services; AI tools delegate to services; authorization is enforced again in services.
- Stage A creates code and documentation only. Do not start Docker or claim tests passed until the user says “开始测试部署”.
