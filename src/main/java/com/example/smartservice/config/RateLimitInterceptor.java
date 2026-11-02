// 在请求进入聊天控制器前检查用户额度，超限时返回重试提示。
package com.example.smartservice.config;

import com.example.smartservice.dto.response.RateLimitResult;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.security.CurrentUserProvider;
import com.example.smartservice.service.RateLimitService;
import jakarta.servlet.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
  private final RateLimitService service;
  private final CurrentUserProvider users;

  public RateLimitInterceptor(RateLimitService s, CurrentUserProvider u) {
    service = s;
    users = u;
  }

  public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object h) {
    RateLimitResult r = service.tryAcquire(users.requireCurrentUser().id());
    res.setHeader("X-RateLimit-Remaining", String.valueOf(r.remaining()));
    if (!r.allowed()) {
      res.setHeader("Retry-After", String.valueOf(Math.max(1, r.retryAfterSeconds())));
      throw new BusinessException("RATE_LIMITED", "请求过于频繁，请稍后重试", HttpStatus.TOO_MANY_REQUESTS);
    }
    return true;
  }
}
