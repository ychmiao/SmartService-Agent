package com.example.smartservice.agent.tools;

import org.springframework.ai.chat.model.ToolContext;

public final class ToolSupport {
  public static final String USER_ID = "authenticatedUserId", REQUEST_ID = "clientRequestId";

  private ToolSupport() {}

  static Long userId(ToolContext c) {
    Object v = c.getContext().get(USER_ID);
    if (v instanceof Number n) return n.longValue();
    throw new IllegalArgumentException("缺少可信用户上下文");
  }

  static String requestId(ToolContext c) {
    Object v = c.getContext().get(REQUEST_ID);
    if (v instanceof String s && !s.isBlank()) return s;
    throw new IllegalArgumentException("缺少请求幂等键");
  }
}
