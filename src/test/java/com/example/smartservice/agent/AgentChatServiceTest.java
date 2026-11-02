// 检查模型回答的封装、跨用户会话隔离和模型异常处理。
package com.example.smartservice.agent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.smartservice.dto.request.ChatRequest;
import com.example.smartservice.exception.BusinessException;
import org.junit.jupiter.api.*;

class AgentChatServiceTest {
  AgentModelGateway gateway = mock(AgentModelGateway.class);
  AgentChatService service = new AgentChatService(gateway);
  ChatRequest req = new ChatRequest("same", "request-1", "你好");

  @Test
  void responseUsesModelOutputAndClientConversationId() {
    when(gateway.execute(1L, req, "1:same")).thenReturn("回答");
    var r = service.chat(1L, req);
    assertEquals("回答", r.answer());
    assertEquals("same", r.conversationId());
  }

  @Test
  void sameConversationIdIsIsolatedByUser() {
    assertNotEquals(
        AgentChatService.conversationKey(1L, "same"), AgentChatService.conversationKey(2L, "same"));
  }

  @Test
  void modelFailureBecomesControlledGatewayError() {
    when(gateway.execute(1L, req, "1:same"))
        .thenThrow(new RuntimeException("secret upstream detail"));
    BusinessException e = assertThrows(BusinessException.class, () -> service.chat(1L, req));
    assertEquals("AI_SERVICE_ERROR", e.code());
    assertFalse(e.getMessage().contains("secret"));
  }
}
