// 检查草稿编号来自执行记录，以及多个来源如何按顺序去重。
package com.example.smartservice.agent;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.*;

class AgentExecutionTraceTest {
  @AfterEach
  void clear() {
    AgentExecutionTrace.clear();
  }

  @Test
  void draftIdComesFromExecutedToolTrace() {
    AgentExecutionTrace.begin();
    AgentExecutionTrace.current().tool("prepareTicket");
    AgentExecutionTrace.current().draft(42L);
    AgentExecutionTrace.State s = AgentExecutionTrace.finish();
    assertEquals(42L, s.draftTicketId());
    assertEquals(List.of("prepareTicket"), s.tools());
  }

  @Test
  void sourcesAreDeduplicatedInExecutionOrder() {
    AgentExecutionTrace.begin();
    AgentExecutionTrace.current().sources(List.of("a.md", "b.md", "a.md"));
    assertEquals(List.of("a.md", "b.md"), AgentExecutionTrace.finish().sources());
  }
}
