// 提供知识重建和工单状态维护的管理员入口。
package com.example.smartservice.controller;

import com.example.smartservice.common.ApiResponse;
import com.example.smartservice.dto.request.UpdateTicketStatusRequest;
import com.example.smartservice.dto.response.ReindexResult;
import com.example.smartservice.entity.SupportTicket;
import com.example.smartservice.security.CurrentUserProvider;
import com.example.smartservice.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
  private final KnowledgeService knowledge;
  private final TicketService tickets;
  private final CurrentUserProvider users;

  public AdminController(KnowledgeService k, TicketService t, CurrentUserProvider u) {
    knowledge = k;
    tickets = t;
    users = u;
  }

  @PostMapping("/knowledge/reindex")
  public ApiResponse<ReindexResult> reindex() {
    return ApiResponse.ok(knowledge.reindex());
  }

  @PatchMapping("/tickets/{id}/status")
  public ApiResponse<SupportTicket> status(
      @PathVariable Long id, @Valid @RequestBody UpdateTicketStatusRequest r) {
    return ApiResponse.ok(
        tickets.updateStatus(users.requireCurrentUser().id(), id, r.status(), r.detail()));
  }
}
