// 检查订单工具如何使用可信用户上下文并拒绝非法参数。
package com.example.smartservice.agent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.smartservice.agent.tools.*;
import com.example.smartservice.entity.CourseOrder;
import com.example.smartservice.service.OrderService;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.model.ToolContext;

class AgentToolsTest {
  OrderService service = mock(OrderService.class);
  OrderTools tools = new OrderTools(service);
  ToolContext context =
      new ToolContext(Map.of(ToolSupport.USER_ID, 1L, ToolSupport.REQUEST_ID, "r1"));

  @BeforeEach
  void trace() {
    AgentExecutionTrace.begin();
  }

  @AfterEach
  void clear() {
    AgentExecutionTrace.clear();
  }

  @Test
  void toolQueriesAuthenticatedUsersOrder() {
    CourseOrder o = new CourseOrder(1L, "ORD001", 1L, "Java", BigDecimal.TEN, "PAID", null, null);
    when(service.getMyOrder(1L, "ORD001")).thenReturn(o);
    assertSame(o, tools.queryOrder("ORD001", context));
    verify(service).getMyOrder(1L, "ORD001");
  }

  @Test
  void toolRejectsMalformedParameter() {
    assertThrows(IllegalArgumentException.class, () -> tools.queryOrder("' OR 1=1", context));
    verifyNoInteractions(service);
  }

  @Test
  void toolRequiresTrustedUserContext() {
    ToolContext empty = new ToolContext(Map.of());
    assertThrows(IllegalStateException.class, () -> tools.listMyOrders(empty));
  }
}
