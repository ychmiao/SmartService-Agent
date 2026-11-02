// 指定管理员希望迁移到的目标状态和处理说明。
package com.example.smartservice.dto.request;

import com.example.smartservice.common.TicketStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTicketStatusRequest(
    @NotNull TicketStatus status, @Size(max = 1000) String detail) {}
