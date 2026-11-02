// 覆盖本人订单、跨用户访问和订单不存在的情况。
package com.example.smartservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.smartservice.entity.CourseOrder;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.mapper.OrderMapper;
import com.example.smartservice.service.impl.OrderServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.*;

class OrderServiceImplTest {
  OrderMapper mapper = mock(OrderMapper.class);
  OrderServiceImpl service = new OrderServiceImpl(mapper);
  CourseOrder alice =
      new CourseOrder(
          1L,
          "ORD-A",
          1L,
          "Java",
          new BigDecimal("99"),
          "PAID",
          LocalDateTime.now(),
          LocalDateTime.now());

  @Test
  void listsCurrentUsersOrders() {
    when(mapper.findByUserId(1L)).thenReturn(List.of(alice));
    assertEquals(List.of(alice), service.listMyOrders(1L));
    verify(mapper).findByUserId(1L);
  }

  @Test
  void rejectsCrossUserOrder() {
    when(mapper.findByOrderNo("ORD-A")).thenReturn(alice);
    BusinessException e =
        assertThrows(BusinessException.class, () -> service.getMyOrder(2L, "ORD-A"));
    assertEquals("FORBIDDEN", e.code());
  }

  @Test
  void reportsMissingOrder() {
    when(mapper.findByOrderNo("X")).thenReturn(null);
    assertEquals(
        "NOT_FOUND",
        assertThrows(BusinessException.class, () -> service.getMyOrder(1L, "X")).code());
  }
}
