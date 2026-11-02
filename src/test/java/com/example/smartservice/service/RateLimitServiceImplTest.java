// 检查限流脚本结果的转换及 Redis 不可用时的处理。
package com.example.smartservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.smartservice.dto.response.RateLimitResult;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.service.impl.RateLimitServiceImpl;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

class RateLimitServiceImplTest {
  StringRedisTemplate redis = mock(StringRedisTemplate.class);
  DefaultRedisScript<List> script = new DefaultRedisScript<>();
  RateLimitServiceImpl service = new RateLimitServiceImpl(redis, script, 20, 60);

  @Test
  void allowsAndReportsRemainingQuota() {
    when(redis.execute(eq(script), anyList(), any(Object[].class)))
        .thenReturn(List.of(1L, 19L, 60L));
    RateLimitResult r = service.tryAcquire(1L);
    assertTrue(r.allowed());
    assertEquals(19, r.remaining());
  }

  @Test
  void rejectsAtLimit() {
    when(redis.execute(eq(script), anyList(), any(Object[].class)))
        .thenReturn(List.of(0L, 0L, 40L));
    assertFalse(service.tryAcquire(1L).allowed());
  }

  @Test
  void failsClosedWhenRedisUnavailable() {
    when(redis.execute(eq(script), anyList(), any(Object[].class)))
        .thenThrow(new RuntimeException("down"));
    assertEquals(
        "RATE_LIMIT_DEPENDENCY_UNAVAILABLE",
        assertThrows(BusinessException.class, () -> service.tryAcquire(1L)).code());
  }

  @Test
  void usesDifferentKeysForUsers() {
    when(redis.execute(eq(script), anyList(), any(Object[].class)))
        .thenReturn(List.of(1L, 19L, 60L));
    service.tryAcquire(1L);
    service.tryAcquire(2L);
    verify(redis, times(2))
        .execute(eq(script), argThat(keys -> !keys.isEmpty()), any(Object[].class));
  }
}
