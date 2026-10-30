package com.example.smartservice.dto.response;

import java.util.List;

public record KnowledgeSearchResult(String context, List<String> sources) {
  public static KnowledgeSearchResult empty() {
    return new KnowledgeSearchResult("未检索到相关知识。", List.of());
  }
}
