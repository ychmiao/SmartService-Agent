// 覆盖草稿幂等、并发确认、审计和状态校验分支。
package com.example.smartservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.smartservice.common.TicketStatus;
import com.example.smartservice.dto.request.PrepareTicketRequest;
import com.example.smartservice.entity.*;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.mapper.*;
import com.example.smartservice.service.impl.TicketServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.*;

class TicketServiceImplTest {
  TicketMapper tickets = mock(TicketMapper.class);
  TicketEventMapper events = mock(TicketEventMapper.class);
  OrderService orders = mock(OrderService.class);
  TicketServiceImpl service = new TicketServiceImpl(tickets, events, orders);
  CourseOrder order = new CourseOrder(5L, "ORD-1", 1L, "Java", BigDecimal.TEN, "PAID", null, null);

  SupportTicket ticket(TicketStatus s, int v) {
    return new SupportTicket(
        9L,
        "TK9",
        1L,
        5L,
        "PLAYBACK",
        "无法播放课程",
        s,
        "key",
        TicketServiceImpl.fingerprint(5L, "PLAYBACK", "无法播放课程"),
        v,
        LocalDateTime.now().plusMinutes(10),
        null,
        null);
  }

  @BeforeEach
  void setup() {
    when(orders.getMyOrder(1L, "ORD-1")).thenReturn(order);
  }

  @Test
  void rejectsInvalidDraftParametersBeforeDatabaseAccess() {
    assertThrows(
        BusinessException.class,
        () -> service.prepareDraft(1L, new PrepareTicketRequest("ORD-1", "", "x", "key")));
    verifyNoInteractions(tickets);
  }

  @Test
  void createsDraftAndAudit() {
    PrepareTicketRequest r = new PrepareTicketRequest("ORD-1", "PLAYBACK", "无法播放课程", "key");
    when(tickets.findByIdempotencyKey(1L, "key")).thenReturn(null, ticket(TicketStatus.DRAFT, 0));
    SupportTicket out = service.prepareDraft(1L, r);
    assertEquals(TicketStatus.DRAFT, out.status());
    verify(tickets).insert(argThat(t -> t.status() == TicketStatus.DRAFT));
    verify(events).insert(any());
  }

  @Test
  void duplicateRequestReturnsSameDraft() {
    SupportTicket old = ticket(TicketStatus.DRAFT, 0);
    when(tickets.findByIdempotencyKey(1L, "key")).thenReturn(old);
    PrepareTicketRequest r = new PrepareTicketRequest("ORD-1", "PLAYBACK", "无法播放课程", "key");
    assertSame(old, service.prepareDraft(1L, r));
    verify(tickets, never()).insert(any());
  }

  @Test
  void sameKeyDifferentPayloadConflicts() {
    SupportTicket old = ticket(TicketStatus.DRAFT, 0);
    when(tickets.findByIdempotencyKey(1L, "key")).thenReturn(old);
    BusinessException e =
        assertThrows(
            BusinessException.class,
            () ->
                service.prepareDraft(
                    1L, new PrepareTicketRequest("ORD-1", "OTHER", "另一段描述", "key")));
    assertEquals("CONFLICT", e.code());
  }

  @Test
  void confirmsDraftExactlyOnce() {
    SupportTicket draft = ticket(TicketStatus.DRAFT, 0), open = ticket(TicketStatus.OPEN, 1);
    when(tickets.findById(9L)).thenReturn(draft, open);
    when(tickets.transition(9L, TicketStatus.DRAFT, TicketStatus.OPEN, 0)).thenReturn(1);
    assertEquals(TicketStatus.OPEN, service.confirm(1L, 9L).status());
    verify(events).insert(argThat(e -> e.toStatus() == TicketStatus.OPEN));
  }

  @Test
  void repeatedConfirmationIsIdempotent() {
    SupportTicket open = ticket(TicketStatus.OPEN, 1);
    when(tickets.findById(9L)).thenReturn(open);
    assertSame(open, service.confirm(1L, 9L));
    verify(events, never()).insert(any());
  }

  @Test
  void concurrentConfirmationReturnsWinner() {
    SupportTicket draft = ticket(TicketStatus.DRAFT, 0), open = ticket(TicketStatus.OPEN, 1);
    when(tickets.findById(9L)).thenReturn(draft, open);
    when(tickets.transition(anyLong(), any(), any(), anyInt())).thenReturn(0);
    assertEquals(TicketStatus.OPEN, service.confirm(1L, 9L).status());
    verify(events, never()).insert(any());
  }

  @Test
  void auditFailurePropagatesSoTransactionCanRollback() {
    SupportTicket draft = ticket(TicketStatus.DRAFT, 0);
    when(tickets.findById(9L)).thenReturn(draft);
    when(tickets.transition(9L, TicketStatus.DRAFT, TicketStatus.OPEN, 0)).thenReturn(1);
    doThrow(new RuntimeException("audit failed")).when(events).insert(any());
    assertThrows(RuntimeException.class, () -> service.confirm(1L, 9L));
  }

  @Test
  void expiredDraftCannotConfirm() {
    SupportTicket expired =
        new SupportTicket(
            9L,
            "TK9",
            1L,
            5L,
            "X",
            "expired",
            TicketStatus.DRAFT,
            "k",
            "fp",
            0,
            LocalDateTime.now().minusSeconds(1),
            null,
            null);
    when(tickets.findById(9L)).thenReturn(expired);
    assertThrows(BusinessException.class, () -> service.confirm(1L, 9L));
    verify(tickets, never()).transition(9L, TicketStatus.DRAFT, TicketStatus.OPEN, 0);
  }

  @Test
  void illegalTransitionRejected() {
    when(tickets.findById(9L)).thenReturn(ticket(TicketStatus.CLOSED, 2));
    assertThrows(
        BusinessException.class, () -> service.updateStatus(3L, 9L, TicketStatus.OPEN, "x"));
  }

  @Test
  void isolatesTicketsByUser() {
    when(tickets.findById(9L)).thenReturn(ticket(TicketStatus.OPEN, 1));
    assertEquals(
        "FORBIDDEN", assertThrows(BusinessException.class, () -> service.getMine(2L, 9L)).code());
  }
}
