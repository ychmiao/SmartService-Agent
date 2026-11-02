// 携带关联订单、问题描述及草稿创建的幂等键。
package com.example.smartservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PrepareTicketRequest(
    @NotBlank String orderNo,
    @NotBlank @Size(max = 40) String issueType,
    @NotBlank @Size(min = 5, max = 2000) String description,
    @NotBlank @Size(max = 100) String idempotencyKey) {}
