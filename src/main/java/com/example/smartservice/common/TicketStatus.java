// 集中定义每种工单状态允许进入的下一状态。
package com.example.smartservice.common;

import java.util.EnumSet;
import java.util.Set;

public enum TicketStatus {
  DRAFT,
  OPEN,
  PROCESSING,
  RESOLVED,
  CLOSED,
  CANCELLED,
  EXPIRED;

  public boolean canTransitionTo(TicketStatus target) {
    return switch (this) {
      case DRAFT -> EnumSet.of(OPEN, CANCELLED, EXPIRED).contains(target);
      case OPEN -> EnumSet.of(PROCESSING, CANCELLED).contains(target);
      case PROCESSING -> EnumSet.of(RESOLVED, CANCELLED).contains(target);
      case RESOLVED -> Set.of(CLOSED, PROCESSING).contains(target);
      case CLOSED, CANCELLED, EXPIRED -> false;
    };
  }
}
