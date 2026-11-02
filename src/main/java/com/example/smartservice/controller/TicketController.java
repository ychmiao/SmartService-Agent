// 处理本人工单的查询与草稿确认请求。
package com.example.smartservice.controller;

import com.example.smartservice.common.ApiResponse;
import com.example.smartservice.entity.SupportTicket;
import com.example.smartservice.security.CurrentUserProvider;
import com.example.smartservice.service.TicketService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
  private final TicketService service;
  private final CurrentUserProvider users;

  public TicketController(TicketService s, CurrentUserProvider u) {
    service = s;
    users = u;
  }

  @GetMapping
  public ApiResponse<List<SupportTicket>> list() {
    return ApiResponse.ok(service.listMine(users.requireCurrentUser().id()));
  }

  @GetMapping("/{id}")
  public ApiResponse<SupportTicket> get(@PathVariable Long id) {
    return ApiResponse.ok(service.getMine(users.requireCurrentUser().id(), id));
  }

  @PostMapping("/{id}/confirm")
  public ApiResponse<SupportTicket> confirm(@PathVariable Long id) {
    return ApiResponse.ok(service.confirm(users.requireCurrentUser().id(), id));
  }
}
