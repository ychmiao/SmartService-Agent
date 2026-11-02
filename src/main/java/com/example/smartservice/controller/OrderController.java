// 将订单查询限制在当前登录用户的业务范围内。
package com.example.smartservice.controller;

import com.example.smartservice.common.ApiResponse;
import com.example.smartservice.entity.CourseOrder;
import com.example.smartservice.security.CurrentUserProvider;
import com.example.smartservice.service.OrderService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService service;
  private final CurrentUserProvider users;

  public OrderController(OrderService s, CurrentUserProvider u) {
    service = s;
    users = u;
  }

  @GetMapping
  public ApiResponse<List<CourseOrder>> list() {
    return ApiResponse.ok(service.listMyOrders(users.requireCurrentUser().id()));
  }

  @GetMapping("/{orderNo}")
  public ApiResponse<CourseOrder> get(@PathVariable String orderNo) {
    return ApiResponse.ok(service.getMyOrder(users.requireCurrentUser().id(), orderNo));
  }
}
