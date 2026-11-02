# 启动本地依赖容器，应用进程单独启动。
$ErrorActionPreference = 'Stop'
if (-not (Test-Path .env)) { Write-Warning '未找到 .env；请在阶段 B 从 .env.example 复制并填写真实配置。' }
docker compose up -d
Write-Host '基础设施已启动；随后运行 mvn spring-boot:run。'
