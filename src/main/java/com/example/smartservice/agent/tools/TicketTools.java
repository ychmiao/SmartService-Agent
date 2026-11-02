// 模型可以准备草稿和查询状态，用户通过独立接口确认提交。
package com.example.smartservice.agent.tools;

import com.example.smartservice.agent.AgentExecutionTrace;
import com.example.smartservice.dto.request.PrepareTicketRequest;
import com.example.smartservice.entity.SupportTicket;
import com.example.smartservice.service.TicketService;
import org.slf4j.*;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class TicketTools {
  private final TicketService service;
  private static final Logger log = LoggerFactory.getLogger(TicketTools.class);

  public TicketTools(TicketService s) {
    service = s;
  }

  @Tool(description = "为当前用户准备一个 DRAFT 售后工单草稿，绝不会正式提交；仅在用户明确要求创建工单且订单明确后调用")
  public SupportTicket prepareTicket(
      @ToolParam(description = "用户自己的完整订单编号") String orderNo,
      @ToolParam(description = "问题类型，例如 PLAYBACK、REFUND、ACCOUNT、PAYMENT") String issueType,
      @ToolParam(description = "5到2000字的问题详情") String description,
      ToolContext c) {
    try {
      AgentExecutionTrace.current().tool("prepareTicket");
      SupportTicket t =
          service.prepareDraft(
              ToolSupport.userId(c),
              new PrepareTicketRequest(orderNo, issueType, description, ToolSupport.requestId(c)));
      AgentExecutionTrace.current().draft(t.id());
      return t;
    } catch (RuntimeException e) {
      log.warn("prepare ticket failed message={}", e.getMessage());
      throw new IllegalStateException("工单草稿创建失败：" + e.getMessage());
    }
  }

  @Tool(description = "按工单数据库 ID 查询当前已认证用户自己的工单状态")
  public SupportTicket queryTicketStatus(
      @ToolParam(description = "工单数据库数字 ID") Long ticketId, ToolContext c) {
    if (ticketId == null || ticketId <= 0) throw new IllegalArgumentException("工单 ID 不合法");
    try {
      AgentExecutionTrace.current().tool("queryTicketStatus");
      return service.getMine(ToolSupport.userId(c), ticketId);
    } catch (RuntimeException e) {
      throw new IllegalStateException("工单查询失败：" + e.getMessage());
    }
  }
}
