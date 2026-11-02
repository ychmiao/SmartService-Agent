// 向模型提供本人订单列表和按订单号查询的入口。
package com.example.smartservice.agent.tools;

import com.example.smartservice.agent.AgentExecutionTrace;
import com.example.smartservice.entity.CourseOrder;
import com.example.smartservice.service.OrderService;
import java.util.List;
import org.slf4j.*;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {
  private static final Logger log = LoggerFactory.getLogger(OrderTools.class);
  private final OrderService service;

  public OrderTools(OrderService s) {
    service = s;
  }

  @Tool(description = "查询当前已认证用户自己的全部课程订单；当用户未给出订单号或需要选择订单时使用")
  public List<CourseOrder> listMyOrders(ToolContext c) {
    return run("listMyOrders", () -> service.listMyOrders(ToolSupport.userId(c)));
  }

  @Tool(description = "根据订单编号查询当前已认证用户自己的单个课程订单，不能查询他人订单")
  public CourseOrder queryOrder(
      @ToolParam(description = "完整订单编号，例如 ORD20260001") String orderNo, ToolContext c) {
    if (orderNo == null || !orderNo.matches("[A-Za-z0-9-]{6,40}"))
      throw new IllegalArgumentException("订单编号格式错误");
    return run("queryOrder", () -> service.getMyOrder(ToolSupport.userId(c), orderNo));
  }

  private <T> T run(String name, java.util.function.Supplier<T> s) {
    long t = System.nanoTime();
    try {
      AgentExecutionTrace.current().tool(name);
      return s.get();
    } catch (RuntimeException e) {
      log.warn("tool failed name={} message={}", name, e.getMessage());
      throw new IllegalStateException("业务工具执行失败：" + e.getMessage());
    } finally {
      log.info("tool={} elapsedMs={}", name, (System.nanoTime() - t) / 1_000_000);
    }
  }
}
