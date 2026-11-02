// 按用户隔离会话，把模型回答与工具实际返回的草稿编号、来源合并。
package com.example.smartservice.agent;

import com.example.smartservice.dto.request.ChatRequest;
import com.example.smartservice.dto.response.ChatResponse;
import com.example.smartservice.exception.BusinessException;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AgentChatService {
  private static final Logger log = LoggerFactory.getLogger(AgentChatService.class);
  private final AgentModelGateway gateway;

  public AgentChatService(AgentModelGateway gateway) {
    this.gateway = gateway;
  }

  public ChatResponse chat(Long userId, ChatRequest req) {
    String serverConversation = conversationKey(userId, req.conversationId());
    AgentExecutionTrace.begin();
    try {
      String answer = gateway.execute(userId, req, serverConversation);
      AgentExecutionTrace.State trace = AgentExecutionTrace.finish();
      log.info(
          "agent completed userId={} conversation={} tools={}",
          userId,
          serverConversation,
          trace.tools());
      return new ChatResponse(req.conversationId(), answer, trace.draftTicketId(), trace.sources());
    } catch (Exception e) {
      AgentExecutionTrace.clear();
      log.error("AI request failed userId={} conversation={}", userId, serverConversation, e);
      throw new BusinessException("AI_SERVICE_ERROR", "智能客服暂时不可用，请稍后重试", HttpStatus.BAD_GATEWAY);
    }
  }

  public static String conversationKey(Long userId, String clientConversationId) {
    return userId + ":" + clientConversationId;
  }
}
