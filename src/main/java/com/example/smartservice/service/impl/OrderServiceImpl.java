// 查询单笔订单后核对所属用户，再向调用方返回订单。
package com.example.smartservice.service.impl;

import com.example.smartservice.entity.CourseOrder;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.mapper.OrderMapper;
import com.example.smartservice.service.OrderService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl implements OrderService {
  private final OrderMapper mapper;

  public OrderServiceImpl(OrderMapper mapper) {
    this.mapper = mapper;
  }

  public List<CourseOrder> listMyOrders(Long userId) {
    return mapper.findByUserId(userId);
  }

  public CourseOrder getMyOrder(Long userId, String orderNo) {
    CourseOrder o = mapper.findByOrderNo(orderNo);
    if (o == null) throw BusinessException.notFound("订单不存在");
    if (!o.userId().equals(userId)) throw BusinessException.forbidden();
    return o;
  }

  public CourseOrder getMyOrderById(Long userId, Long id) {
    CourseOrder o = mapper.findById(id);
    if (o == null) throw BusinessException.notFound("订单不存在");
    if (!o.userId().equals(userId)) throw BusinessException.forbidden();
    return o;
  }
}
