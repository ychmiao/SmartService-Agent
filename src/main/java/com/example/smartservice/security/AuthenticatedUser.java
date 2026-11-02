// 表示认证成功后的用户编号、用户名与角色。
package com.example.smartservice.security;

public record AuthenticatedUser(Long id, String username, String role) {}
