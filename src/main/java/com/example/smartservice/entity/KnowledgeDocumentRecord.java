package com.example.smartservice.entity;

import java.time.LocalDateTime;

public record KnowledgeDocumentRecord(
    Long id, String sourcePath, String contentHash, String version, LocalDateTime indexedAt) {}
