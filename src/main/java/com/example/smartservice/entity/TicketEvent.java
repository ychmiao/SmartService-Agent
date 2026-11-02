// 记录工单状态变化及操作者类型，用于审计。
package com.example.smartservice.entity;

import com.example.smartservice.common.TicketStatus;
import java.time.LocalDateTime;

public record TicketEvent(
    Long id,
    Long ticketId,
    TicketStatus fromStatus,
    TicketStatus toStatus,
    String actorType,
    String detail,
    LocalDateTime createdAt) {}
