# 通过 HTTP 请求检查服务的主要入口。
param([string]$BaseUrl='http://localhost:8080',[string]$Username='alice',[string]$Password='password')
$ErrorActionPreference='Stop'
$pair=[Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${Username}:${Password}"));$headers=@{Authorization="Basic $pair"}
Invoke-RestMethod "$BaseUrl/actuator/health"
Invoke-RestMethod "$BaseUrl/api/orders" -Headers $headers
$body=@{conversationId='smoke';clientRequestId=[guid]::NewGuid().ToString();message='请列出我的订单'}|ConvertTo-Json
Invoke-RestMethod "$BaseUrl/api/chat" -Method Post -Headers $headers -ContentType 'application/json' -Body $body
