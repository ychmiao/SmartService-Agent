// 将数据库账户转换成 Spring Security 使用的登录主体。
package com.example.smartservice.security;

import com.example.smartservice.entity.AppUser;
import com.example.smartservice.mapper.UserMapper;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
  private final UserMapper mapper;

  public DatabaseUserDetailsService(UserMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public UserDetails loadUserByUsername(String username) {
    AppUser u = mapper.findByUsername(username);
    if (u == null) throw new UsernameNotFoundException("用户不存在");
    return new DbPrincipal(u.id(), u.username(), u.passwordHash(), u.role());
  }

  public record DbPrincipal(Long id, String username, String password, String role)
      implements UserDetails {
    @Override
    public List<SimpleGrantedAuthority> getAuthorities() {
      return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
      return password;
    }

    @Override
    public String getUsername() {
      return username;
    }

    @Override
    public boolean isAccountNonExpired() {
      return true;
    }

    @Override
    public boolean isAccountNonLocked() {
      return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
      return true;
    }

    @Override
    public boolean isEnabled() {
      return true;
    }
  }
}
