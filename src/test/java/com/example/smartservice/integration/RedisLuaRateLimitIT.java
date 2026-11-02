// 使用 Redis 检查并发计数、用户隔离和窗口切换。
package com.example.smartservice.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.example.smartservice.service.RateLimitService;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.*;

/** 阶段 B 对真实 Redis 验证窗口过期、不同用户、并发原子计数。 */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("integration")
@TestPropertySource(properties = {"app.rate-limit.limit=3", "app.rate-limit.window-seconds=2"})
class RedisLuaRateLimitIT {
  @Autowired StringRedisTemplate redis;
  @Autowired RateLimitService limiter;

  @Test
  void redisPingIsPong() {
    assertEquals("PONG", redis.getConnectionFactory().getConnection().ping());
  }

  @Test
  void fourthRequestIsRejectedAndUsersAreIsolated() throws Exception {
    awaitFreshWindow();
    long a = System.nanoTime(), b = a + 1;
    assertTrue(limiter.tryAcquire(a).allowed());
    assertTrue(limiter.tryAcquire(a).allowed());
    assertTrue(limiter.tryAcquire(a).allowed());
    assertFalse(limiter.tryAcquire(a).allowed());
    assertTrue(limiter.tryAcquire(b).allowed());
  }

  @Test
  void concurrentCounterNeverAllowsMoreThanLimit() throws Exception {
    awaitFreshWindow();
    long u = System.nanoTime();
    try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
      var futures =
          java.util.stream.IntStream.range(0, 20)
              .mapToObj(i -> pool.submit(() -> limiter.tryAcquire(u).allowed()))
              .toList();
      int allowed = 0;
      for (var f : futures) if (f.get()) allowed++;
      assertEquals(3, allowed);
    }
  }

  @Test
  void windowExpires() throws Exception {
    awaitFreshWindow();
    long u = System.nanoTime();
    for (int i = 0; i < 3; i++) assertTrue(limiter.tryAcquire(u).allowed());
    assertFalse(limiter.tryAcquire(u).allowed());
    Thread.sleep(2100);
    assertTrue(limiter.tryAcquire(u).allowed());
  }

  private void awaitFreshWindow() throws InterruptedException {
    long elapsedInWindow = System.currentTimeMillis() % 2000;
    if (elapsedInWindow > 1000) {
      Thread.sleep(2100 - elapsedInWindow);
    }
  }
}
