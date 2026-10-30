package com.example.smartservice.entity;

import com.example.smartservice.common.TicketStatus;
import java.time.LocalDateTime;

public record SupportTicket(
    Long id,
    String ticketNo,
    Long userId,
    Long orderId,
    String issueType,
    String description,
    TicketStatus status,
    String idempotencyKey,
    String requestFingerprint,
    Integer version,
    LocalDateTime expiresAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {}
