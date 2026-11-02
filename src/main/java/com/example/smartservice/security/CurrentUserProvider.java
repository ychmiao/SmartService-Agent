// 从安全上下文取得当前用户，供控制器传递可信身份。
package com.example.smartservice.security;

import com.example.smartservice.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {
  public AuthenticatedUser requireCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof DatabaseUserDetailsService.DbPrincipal p))
      throw new BusinessException("UNAUTHENTICATED", "请先登录", HttpStatus.UNAUTHORIZED);
    return new AuthenticatedUser(p.id(), p.getUsername(), p.role());
  }
}
