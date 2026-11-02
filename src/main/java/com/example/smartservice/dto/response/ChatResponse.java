// 聊天结果同时携带回答正文、可确认的草稿编号与知识来源。
package com.example.smartservice.dto.response;

import java.util.List;

public record ChatResponse(
    String conversationId, String answer, Long draftTicketId, List<String> sources) {}
