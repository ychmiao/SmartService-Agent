// 检查合法工单处理路径与终态限制。
package com.example.smartservice.common;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TicketStatusTest {
  @Test
  void supportsDefinedHappyPath() {
    assertTrue(TicketStatus.DRAFT.canTransitionTo(TicketStatus.OPEN));
    assertTrue(TicketStatus.OPEN.canTransitionTo(TicketStatus.PROCESSING));
    assertTrue(TicketStatus.PROCESSING.canTransitionTo(TicketStatus.RESOLVED));
    assertTrue(TicketStatus.RESOLVED.canTransitionTo(TicketStatus.CLOSED));
  }

  @Test
  void terminalStateCannotReopen() {
    assertFalse(TicketStatus.CLOSED.canTransitionTo(TicketStatus.OPEN));
  }
}
