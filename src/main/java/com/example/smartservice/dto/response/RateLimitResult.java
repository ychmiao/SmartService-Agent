// 封装限流判断、剩余额度和建议重试秒数。
package com.example.smartservice.dto.response;

public record RateLimitResult(boolean allowed, long remaining, long retryAfterSeconds) {}
