// 将检索到的文本上下文与去重后的来源一起返回。
package com.example.smartservice.dto.response;

import java.util.List;

public record KnowledgeSearchResult(String context, List<String> sources) {
  public static KnowledgeSearchResult empty() {
    return new KnowledgeSearchResult("未检索到相关知识。", List.of());
  }
}
