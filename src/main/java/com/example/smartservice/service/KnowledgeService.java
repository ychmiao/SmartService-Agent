// 定义知识检索和索引重建的业务入口。
package com.example.smartservice.service;

import com.example.smartservice.dto.response.KnowledgeSearchResult;
import com.example.smartservice.dto.response.ReindexResult;

public interface KnowledgeService {
  KnowledgeSearchResult search(String query);

  ReindexResult reindex();
}
