// 定义当前用户的订单列表与单笔查询能力。
package com.example.smartservice.service;

import com.example.smartservice.entity.CourseOrder;
import java.util.List;

public interface OrderService {
  List<CourseOrder> listMyOrders(Long userId);

  CourseOrder getMyOrder(Long userId, String orderNo);

  CourseOrder getMyOrderById(Long userId, Long orderId);
}
