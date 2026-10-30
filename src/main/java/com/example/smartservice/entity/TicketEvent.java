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
