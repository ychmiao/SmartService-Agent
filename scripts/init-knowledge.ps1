# 以管理员身份请求重建知识索引。
param([string]$BaseUrl='http://localhost:8080',[string]$Username='admin',[string]$Password='password')
$ErrorActionPreference='Stop'
$pair=[Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${Username}:${Password}"))
Invoke-RestMethod "$BaseUrl/api/admin/knowledge/reindex" -Method Post -Headers @{Authorization="Basic $pair"}
