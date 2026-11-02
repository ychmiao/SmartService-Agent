// 记录知识文件的内容摘要，供重建时判断内容是否变化。
package com.example.smartservice.entity;

import java.time.LocalDateTime;

public record KnowledgeDocumentRecord(
    Long id, String sourcePath, String contentHash, String version, LocalDateTime indexedAt) {}
