// 将按用户限流的拦截器绑定到聊天接口。
package com.example.smartservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
  private final RateLimitInterceptor limiter;

  public WebConfig(RateLimitInterceptor l) {
    limiter = l;
  }

  public void addInterceptors(InterceptorRegistry r) {
    r.addInterceptor(limiter).addPathPatterns("/api/chat");
  }
}
