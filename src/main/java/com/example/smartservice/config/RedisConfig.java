// 将类路径下的限流脚本注册为可通过 Redis 客户端执行的对象。
package com.example.smartservice.config;

import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
public class RedisConfig {
  @Bean
  DefaultRedisScript<List> rateLimitScript() {
    DefaultRedisScript<List> s = new DefaultRedisScript<>();
    s.setLocation(new ClassPathResource("redis/rate-limit.lua"));
    s.setResultType(List.class);
    return s;
  }
}
