// 通过数据库检查草稿确认后保存的状态和审计事件。
package com.example.smartservice.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.example.smartservice.common.TicketStatus;
import com.example.smartservice.dto.request.PrepareTicketRequest;
import com.example.smartservice.mapper.*;
import com.example.smartservice.service.TicketService;
import javax.sql.DataSource;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** 阶段 B 使用 Testcontainers/真实 MySQL 补充执行：并发确认、唯一索引、审计失败回滚。 */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("integration")
class MySqlTicketTransactionIT {
  @Autowired DataSource dataSource;
  @Autowired TicketService tickets;
  @Autowired UserMapper users;
  @Autowired TicketEventMapper events;

  @Test
  void mysqlConnectionIsUsable() throws Exception {
    try (var c = dataSource.getConnection();
        var s = c.createStatement();
        var r = s.executeQuery("SELECT 1")) {
      assertTrue(r.next());
      assertEquals(1, r.getInt(1));
    }
  }

  @Test
  @Transactional
  void draftConfirmationPersistsOneAuditTransition() {
    var alice = users.findByUsername("alice");
    String key = "it-" + System.nanoTime();
    var draft =
        tickets.prepareDraft(
            alice.id(), new PrepareTicketRequest("ORD20260001", "PLAYBACK", "集成测试无法播放", key));
    assertEquals(TicketStatus.DRAFT, draft.status());
    var open = tickets.confirm(alice.id(), draft.id());
    assertEquals(TicketStatus.OPEN, open.status());
    assertEquals(
        1,
        events.findByTicketId(open.id()).stream()
            .filter(e -> e.fromStatus() == TicketStatus.DRAFT && e.toStatus() == TicketStatus.OPEN)
            .count());
  }
}
