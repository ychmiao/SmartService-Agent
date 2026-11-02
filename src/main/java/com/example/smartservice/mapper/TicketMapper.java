// 读写工单，更新状态时同时核对原状态和版本号。
package com.example.smartservice.mapper;

import com.example.smartservice.common.TicketStatus;
import com.example.smartservice.entity.SupportTicket;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface TicketMapper {
  @Select("SELECT * FROM support_ticket WHERE user_id=#{userId} ORDER BY created_at DESC")
  List<SupportTicket> findByUserId(Long userId);

  @Select("SELECT * FROM support_ticket WHERE id=#{id}")
  SupportTicket findById(Long id);

  @Select("SELECT * FROM support_ticket WHERE user_id=#{userId} AND idempotency_key=#{key}")
  SupportTicket findByIdempotencyKey(@Param("userId") Long userId, @Param("key") String key);

  @Insert(
      "INSERT INTO support_ticket(ticket_no,user_id,order_id,issue_type,description,status,idempotency_key,request_fingerprint,version,expires_at) VALUES(#{ticketNo},#{userId},#{orderId},#{issueType},#{description},#{status},#{idempotencyKey},#{requestFingerprint},0,#{expiresAt})")
  int insert(SupportTicket ticket);

  @Update(
      "UPDATE support_ticket SET status=#{toStatus},version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=#{id} AND status=#{fromStatus} AND version=#{version} AND (#{fromStatus} <> 'DRAFT' OR expires_at > CURRENT_TIMESTAMP)")
  int transition(
      @Param("id") Long id,
      @Param("fromStatus") TicketStatus fromStatus,
      @Param("toStatus") TicketStatus toStatus,
      @Param("version") Integer version);

  @Update(
      "UPDATE support_ticket SET status='EXPIRED',version=version+1,updated_at=CURRENT_TIMESTAMP WHERE status='DRAFT' AND expires_at<=#{now}")
  int expireDrafts(LocalDateTime now);
}
