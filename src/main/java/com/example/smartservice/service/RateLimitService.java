package com.example.smartservice.service;

import com.example.smartservice.dto.response.RateLimitResult;

public interface RateLimitService {
  RateLimitResult tryAcquire(Long userId);
}
