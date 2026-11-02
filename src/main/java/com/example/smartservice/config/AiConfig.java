// 为聊天客户端配置进程内的窗口记忆，按会话标识读取历史消息。
package com.example.smartservice.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.*;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.*;

@Configuration
public class AiConfig {
  @Bean
  ChatMemory chatMemory(
      @org.springframework.beans.factory.annotation.Value("${app.ai.memory.max-messages:20}")
          int max) {
    return MessageWindowChatMemory.builder()
        .chatMemoryRepository(new InMemoryChatMemoryRepository())
        .maxMessages(max)
        .build();
  }

  @Bean
  ChatClient chatClient(ChatModel model, ChatMemory memory) {
    return ChatClient.builder(model)
        .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
        .build();
  }
}
