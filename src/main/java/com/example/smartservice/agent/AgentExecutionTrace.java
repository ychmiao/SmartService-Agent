// 记录一次同步对话中执行过的工具；请求结束时清理线程上的状态。
package com.example.smartservice.agent;

import java.util.*;

public final class AgentExecutionTrace {
  private AgentExecutionTrace() {}

  private static final ThreadLocal<State> LOCAL = new ThreadLocal<>();

  public static void begin() {
    LOCAL.set(new State());
  }

  public static State current() {
    State s = LOCAL.get();
    if (s == null) throw new IllegalStateException("agent trace missing");
    return s;
  }

  public static State finish() {
    State s = current();
    LOCAL.remove();
    return s;
  }

  public static void clear() {
    LOCAL.remove();
  }

  public static final class State {
    private Long draftTicketId;
    private final LinkedHashSet<String> sources = new LinkedHashSet<>();
    private final List<String> tools = new ArrayList<>();

    public void tool(String n) {
      tools.add(n);
    }

    public void draft(Long id) {
      draftTicketId = id;
    }

    public void sources(Collection<String> s) {
      sources.addAll(s);
    }

    public Long draftTicketId() {
      return draftTicketId;
    }

    public List<String> sources() {
      return List.copyOf(sources);
    }

    public List<String> tools() {
      return List.copyOf(tools);
    }
  }
}
