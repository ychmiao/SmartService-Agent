// 管理草稿去重、归属校验与状态迁移，在同一事务内写入工单事件。
package com.example.smartservice.service.impl;

import com.example.smartservice.common.TicketStatus;
import com.example.smartservice.dto.request.PrepareTicketRequest;
import com.example.smartservice.entity.*;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.mapper.*;
import com.example.smartservice.service.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import org.slf4j.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketServiceImpl implements TicketService {
  private static final Logger log = LoggerFactory.getLogger(TicketServiceImpl.class);
  private final TicketMapper tickets;
  private final TicketEventMapper events;
  private final OrderService orders;

  public TicketServiceImpl(TicketMapper tickets, TicketEventMapper events, OrderService orders) {
    this.tickets = tickets;
    this.events = events;
    this.orders = orders;
  }

  @Override
  @Transactional
  public SupportTicket prepareDraft(Long userId, PrepareTicketRequest r) {
    if (r == null
        || r.orderNo() == null
        || r.orderNo().isBlank()
        || r.issueType() == null
        || r.issueType().isBlank()
        || r.issueType().length() > 40
        || r.description() == null
        || r.description().trim().length() < 5
        || r.description().length() > 2000
        || r.idempotencyKey() == null
        || r.idempotencyKey().isBlank()
        || r.idempotencyKey().length() > 100)
      throw new BusinessException("VALIDATION_ERROR", "工单草稿参数不合法", HttpStatus.BAD_REQUEST);
    CourseOrder order = orders.getMyOrder(userId, r.orderNo());
    String fingerprint = fingerprint(order.id(), r.issueType(), r.description());
    SupportTicket existing = tickets.findByIdempotencyKey(userId, r.idempotencyKey());
    if (existing != null) return sameOrConflict(existing, fingerprint);
    String no =
        "TK"
            + java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")
                .format(LocalDateTime.now())
            + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
    SupportTicket draft =
        new SupportTicket(
            null,
            no,
            userId,
            order.id(),
            r.issueType().trim(),
            r.description().trim(),
            TicketStatus.DRAFT,
            r.idempotencyKey(),
            fingerprint,
            0,
            LocalDateTime.now().plusMinutes(30),
            null,
            null);
    try {
      tickets.insert(draft);
    } catch (DuplicateKeyException ex) {
      return sameOrConflict(tickets.findByIdempotencyKey(userId, r.idempotencyKey()), fingerprint);
    }
    SupportTicket created = tickets.findByIdempotencyKey(userId, r.idempotencyKey());
    events.insert(
        new TicketEvent(
            null, created.id(), null, TicketStatus.DRAFT, "USER", "Agent 已准备草稿，等待用户确认", null));
    log.info(
        "ticket draft created requestId={} userId={} ticketId={}",
        MDC.get("requestId"),
        userId,
        created.id());
    return created;
  }

  private SupportTicket sameOrConflict(SupportTicket t, String fp) {
    if (t == null)
      throw new BusinessException("CONCURRENT_CONFLICT", "并发创建冲突，请重试", HttpStatus.CONFLICT);
    if (!t.requestFingerprint().equals(fp)) throw BusinessException.conflict("相同幂等键对应不同工单内容");
    return t;
  }

  @Override
  @Transactional
  public SupportTicket confirm(Long userId, Long id) {
    SupportTicket t = getMine(userId, id);
    if (t.status() == TicketStatus.OPEN) return t;
    if (t.status() != TicketStatus.DRAFT) throw BusinessException.conflict("仅草稿工单可以确认");
    if (!t.expiresAt().isAfter(LocalDateTime.now())) throw BusinessException.conflict("工单草稿已过期");
    if (tickets.transition(t.id(), TicketStatus.DRAFT, TicketStatus.OPEN, t.version()) != 1) {
      SupportTicket latest = getMine(userId, id);
      if (latest.status() == TicketStatus.OPEN) return latest;
      throw BusinessException.conflict("工单状态已变化，请刷新后重试");
    }
    events.insert(
        new TicketEvent(null, id, TicketStatus.DRAFT, TicketStatus.OPEN, "USER", "用户确认提交", null));
    log.info(
        "ticket confirmed requestId={} userId={} ticketId={}", MDC.get("requestId"), userId, id);
    return getMine(userId, id);
  }

  public List<SupportTicket> listMine(Long userId) {
    return tickets.findByUserId(userId);
  }

  public SupportTicket getMine(Long userId, Long id) {
    SupportTicket t = tickets.findById(id);
    if (t == null) throw BusinessException.notFound("工单不存在");
    if (!t.userId().equals(userId)) throw BusinessException.forbidden();
    return t;
  }

  @Override
  @Transactional
  public SupportTicket updateStatus(Long adminId, Long id, TicketStatus target, String detail) {
    SupportTicket t = tickets.findById(id);
    if (t == null) throw BusinessException.notFound("工单不存在");
    if (!t.status().canTransitionTo(target))
      throw BusinessException.conflict("非法状态转换: " + t.status() + " -> " + target);
    if (tickets.transition(id, t.status(), target, t.version()) != 1)
      throw BusinessException.conflict("工单状态已被其他操作更新");
    events.insert(
        new TicketEvent(
            null,
            id,
            t.status(),
            target,
            "ADMIN",
            "adminId=" + adminId + "; " + Optional.ofNullable(detail).orElse(""),
            null));
    return tickets.findById(id);
  }

  private static String sha256(String value) {
    try {
      return java.util.HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  public static String fingerprint(Long orderId, String issueType, String description) {
    return sha256(orderId + "|" + issueType.trim() + "|" + description.trim());
  }
}
