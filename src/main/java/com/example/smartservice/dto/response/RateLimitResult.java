package com.example.smartservice.dto.response;

public record RateLimitResult(boolean allowed, long remaining, long retryAfterSeconds) {}
