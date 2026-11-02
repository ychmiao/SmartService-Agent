// 判断指定用户在当前窗口内是否还有聊天额度。
package com.example.smartservice.service;

import com.example.smartservice.dto.response.RateLimitResult;

public interface RateLimitService {
  RateLimitResult tryAcquire(Long userId);
}
