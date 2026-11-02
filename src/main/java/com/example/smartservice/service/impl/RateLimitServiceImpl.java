// 按用户和固定时间窗口生成计数键，在 Redis 中原子判断请求额度。
package com.example.smartservice.service.impl;

import com.example.smartservice.dto.response.RateLimitResult;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.service.RateLimitService;
import java.time.Instant;
import java.util.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RateLimitServiceImpl implements RateLimitService {
  private static final Logger log = LoggerFactory.getLogger(RateLimitServiceImpl.class);
  private final StringRedisTemplate redis;
  private final DefaultRedisScript<List> script;
  private final int limit;
  private final int window;

  public RateLimitServiceImpl(
      StringRedisTemplate redis,
      DefaultRedisScript<List> script,
      @Value("${app.rate-limit.limit:20}") int limit,
      @Value("${app.rate-limit.window-seconds:60}") int window) {
    this.redis = redis;
    this.script = script;
    this.limit = limit;
    this.window = window;
  }

  public RateLimitResult tryAcquire(Long userId) {
    long bucket = Instant.now().getEpochSecond() / window;
    String key = "rate:chat:{" + userId + "}:" + bucket;
    try {
      List<?> r =
          redis.execute(script, List.of(key), String.valueOf(limit), String.valueOf(window));
      if (r == null || r.size() < 3) throw new IllegalStateException("invalid redis result");
      RateLimitResult out =
          new RateLimitResult(
              ((Number) r.get(0)).longValue() == 1,
              ((Number) r.get(1)).longValue(),
              ((Number) r.get(2)).longValue());
      log.info(
          "rate limit userId={} allowed={} remaining={}", userId, out.allowed(), out.remaining());
      return out;
    } catch (Exception ex) {
      log.error("Redis rate limiter unavailable, fail closed userId={}", userId, ex);
      throw new BusinessException(
          "RATE_LIMIT_DEPENDENCY_UNAVAILABLE", "限流服务暂不可用，请稍后重试", HttpStatus.SERVICE_UNAVAILABLE);
    }
  }
}
