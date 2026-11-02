// 将提示词、会话记忆和工具交给模型，认证用户编号通过工具上下文传递。
package com.example.smartservice.agent;

import com.example.smartservice.agent.tools.*;
import com.example.smartservice.dto.request.ChatRequest;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

@Component
public class AgentModelGateway {
  private final ChatClient client;
  private final OrderTools orders;
  private final KnowledgeTools knowledge;
  private final TicketTools tickets;

  public AgentModelGateway(ChatClient c, OrderTools o, KnowledgeTools k, TicketTools t) {
    client = c;
    orders = o;
    knowledge = k;
    tickets = t;
  }

  public String execute(Long userId, ChatRequest req, String conversationKey) {
    return client
        .prompt()
        .system(AgentSystemPrompt.TEXT)
        .user(req.message())
        .tools(orders, knowledge, tickets)
        .toolContext(
            Map.of(ToolSupport.USER_ID, userId, ToolSupport.REQUEST_ID, req.clientRequestId()))
        .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationKey))
        .call()
        .content();
  }
}
