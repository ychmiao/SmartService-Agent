package com.example.smartservice.dto.response;

import java.util.List;

public record ChatResponse(
    String conversationId, String answer, Long draftTicketId, List<String> sources) {}
