// 表示用户购买的课程及订单金额、状态等信息。
package com.example.smartservice.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CourseOrder(
    Long id,
    String orderNo,
    Long userId,
    String courseName,
    BigDecimal amount,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {}
