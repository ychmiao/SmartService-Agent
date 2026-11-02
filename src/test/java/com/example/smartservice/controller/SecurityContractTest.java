// 检查匿名请求与普通用户访问管理员接口时的权限边界。
package com.example.smartservice.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.smartservice.config.SecurityConfig;
import com.example.smartservice.mapper.*;
import com.example.smartservice.security.CurrentUserProvider;
import com.example.smartservice.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class SecurityContractTest {
  @Autowired MockMvc mvc;
  @MockitoBean KnowledgeService knowledge;
  @MockitoBean TicketService tickets;
  @MockitoBean RateLimitService rateLimitService;
  @MockitoBean CurrentUserProvider users;
  @MockitoBean UserMapper userMapper;
  @MockitoBean OrderMapper orderMapper;
  @MockitoBean TicketMapper ticketMapper;
  @MockitoBean TicketEventMapper ticketEventMapper;
  @MockitoBean KnowledgeDocumentMapper knowledgeDocumentMapper;

  @Test
  void unauthenticatedUserIsRejected() throws Exception {
    mvc.perform(post("/api/admin/knowledge/reindex")).andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(roles = "USER")
  void normalUserCannotAccessAdminApi() throws Exception {
    mvc.perform(post("/api/admin/knowledge/reindex")).andExpect(status().isForbidden());
  }
}
