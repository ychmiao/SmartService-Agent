// 映射用户表中的账户、密码哈希和角色。
package com.example.smartservice.entity;

import java.time.LocalDateTime;

public record AppUser(
    Long id, String username, String passwordHash, String role, LocalDateTime createdAt) {}
