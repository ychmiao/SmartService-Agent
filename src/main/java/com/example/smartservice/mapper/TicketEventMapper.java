// 追加工单审计事件，并按时间查询事件历史。
package com.example.smartservice.mapper;

import com.example.smartservice.entity.TicketEvent;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface TicketEventMapper {
  @Insert(
      "INSERT INTO ticket_event(ticket_id,from_status,to_status,actor_type,detail) VALUES(#{ticketId},#{fromStatus},#{toStatus},#{actorType},#{detail})")
  int insert(TicketEvent event);

  @Select("SELECT * FROM ticket_event WHERE ticket_id=#{ticketId} ORDER BY created_at,id")
  List<TicketEvent> findByTicketId(Long ticketId);
}
