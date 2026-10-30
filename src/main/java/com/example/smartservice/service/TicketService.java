package com.example.smartservice.service;

import com.example.smartservice.common.TicketStatus;
import com.example.smartservice.dto.request.PrepareTicketRequest;
import com.example.smartservice.entity.SupportTicket;
import java.util.List;

public interface TicketService {
  SupportTicket prepareDraft(Long userId, PrepareTicketRequest request);

  SupportTicket confirm(Long userId, Long id);

  List<SupportTicket> listMine(Long userId);

  SupportTicket getMine(Long userId, Long id);

  SupportTicket updateStatus(Long adminId, Long id, TicketStatus status, String detail);
}
