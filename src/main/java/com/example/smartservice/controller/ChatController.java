// 从登录身份取得用户编号，再把聊天请求交给智能客服服务。
package com.example.smartservice.controller;

import com.example.smartservice.agent.AgentChatService;
import com.example.smartservice.common.ApiResponse;
import com.example.smartservice.dto.request.ChatRequest;
import com.example.smartservice.dto.response.ChatResponse;
import com.example.smartservice.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
  private final AgentChatService agent;
  private final CurrentUserProvider users;

  public ChatController(AgentChatService a, CurrentUserProvider u) {
    agent = a;
    users = u;
  }

  @PostMapping
  public ApiResponse<ChatResponse> chat(@Valid @RequestBody ChatRequest r) {
    return ApiResponse.ok(agent.chat(users.requireCurrentUser().id(), r));
  }
}
