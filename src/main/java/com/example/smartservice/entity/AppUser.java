package com.example.smartservice.entity;

import java.time.LocalDateTime;

public record AppUser(
    Long id, String username, String passwordHash, String role, LocalDateTime createdAt) {}
