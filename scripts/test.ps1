# 执行默认 Maven 测试集。
$ErrorActionPreference='Stop'
Write-Host '运行单元测试（默认排除 integration 标签）'
mvn test
Write-Host '真实依赖集成测试需在环境就绪后单独运行：mvn test -Dgroups=integration'
