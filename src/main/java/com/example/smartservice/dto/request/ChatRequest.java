package com.example.smartservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
    @NotBlank @Size(max = 80) String conversationId,
    @NotBlank @Size(max = 80) String clientRequestId,
    @NotBlank @Size(max = 2000) String message) {}
