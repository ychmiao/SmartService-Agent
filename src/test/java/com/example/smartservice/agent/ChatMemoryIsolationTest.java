// 检查窗口记忆能保留多轮消息并隔离不同用户。
package com.example.smartservice.agent;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.*;
import org.springframework.ai.chat.messages.UserMessage;

class ChatMemoryIsolationTest {
  @Test
  void retainsMultipleTurnsWithinWindow() {
    ChatMemory m = MessageWindowChatMemory.builder().maxMessages(4).build();
    m.add("1:c", new UserMessage("第一轮"));
    m.add("1:c", new UserMessage("第二轮"));
    assertEquals(2, m.get("1:c").size());
  }

  @Test
  void sameClientConversationAcrossUsersIsIsolated() {
    ChatMemory m = MessageWindowChatMemory.builder().build();
    m.add("1:same", new UserMessage("Alice 内容"));
    m.add("2:same", new UserMessage("Bob 内容"));
    assertEquals("Alice 内容", m.get("1:same").getFirst().getText());
    assertEquals("Bob 内容", m.get("2:same").getFirst().getText());
  }
}
