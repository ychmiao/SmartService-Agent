// 使用参数化 SQL 查询用户的课程订单。
package com.example.smartservice.mapper;

import com.example.smartservice.entity.CourseOrder;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface OrderMapper {
  @Select(
      "SELECT id,order_no,user_id,course_name,amount,status,created_at,updated_at FROM course_order WHERE user_id=#{userId} ORDER BY created_at DESC")
  List<CourseOrder> findByUserId(Long userId);

  @Select(
      "SELECT id,order_no,user_id,course_name,amount,status,created_at,updated_at FROM course_order WHERE order_no=#{orderNo}")
  CourseOrder findByOrderNo(String orderNo);

  @Select(
      "SELECT id,order_no,user_id,course_name,amount,status,created_at,updated_at FROM course_order WHERE id=#{id}")
  CourseOrder findById(Long id);
}
