// 核对前端调用的接口路径和聊天请求字段。
package com.example.smartservice.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.example.smartservice.dto.request.ChatRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;
import org.junit.jupiter.api.*;

class ApiContractTest {
  ObjectMapper mapper = new ObjectMapper();

  @Test
  void chatRequestMatchesFrontendContract() throws Exception {
    ChatRequest r =
        mapper.readValue(
            "{\"conversationId\":\"s1\",\"clientRequestId\":\"r1\",\"message\":\"你好\"}",
            ChatRequest.class);
    assertEquals("s1", r.conversationId());
    assertEquals("r1", r.clientRequestId());
  }

  @Test
  void frontendCallsRealBackendEndpoints() throws Exception {
    String js = Files.readString(Path.of("src/main/resources/static/js/app.js"));
    assertTrue(js.contains("/api/chat"));
    assertTrue(js.contains("/api/orders"));
    assertTrue(js.contains("/api/tickets/"));
  }
}
