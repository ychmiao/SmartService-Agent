// 覆盖知识检索结果、空结果、依赖故障及重叠分块。
package com.example.smartservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.smartservice.config.KnowledgeProperties;
import com.example.smartservice.dto.response.KnowledgeSearchResult;
import com.example.smartservice.mapper.KnowledgeDocumentMapper;
import com.example.smartservice.service.impl.KnowledgeServiceImpl;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.*;

class KnowledgeServiceImplTest {
  VectorStore store = mock(VectorStore.class);
  EmbeddingModel embedding = mock(EmbeddingModel.class);
  KnowledgeDocumentMapper mapper = mock(KnowledgeDocumentMapper.class);
  KnowledgeProperties props = new KnowledgeProperties("file:knowledge/*.md", 100, 10, 3, .6, 3);
  KnowledgeServiceImpl service = new KnowledgeServiceImpl(store, embedding, mapper, props);

  @Test
  void returnsRagContextAndSources() {
    Document d =
        Document.builder()
            .id("1")
            .text("清理缓存后重试")
            .metadata(Map.of("source", "playback-faq.md"))
            .build();
    when(store.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(d));
    KnowledgeSearchResult r = service.search("无法播放");
    assertTrue(r.context().contains("清理缓存"));
    assertEquals(List.of("playback-faq.md"), r.sources());
  }

  @Test
  void handlesEmptyRagResult() {
    when(store.similaritySearch(any(SearchRequest.class))).thenReturn(List.of());
    assertTrue(service.search("未知问题").sources().isEmpty());
  }

  @Test
  void wrapsEmbeddingOrVectorFailure() {
    when(store.similaritySearch(any(SearchRequest.class)))
        .thenThrow(new RuntimeException("remote down"));
    assertEquals(
        "RAG_UNAVAILABLE",
        assertThrows(
                com.example.smartservice.exception.BusinessException.class,
                () -> service.search("x"))
            .code());
  }

  @Test
  void chunksWithOverlapWithoutLosingTail() {
    List<String> r = KnowledgeServiceImpl.chunk("abcdefghij", 6, 2);
    assertEquals(List.of("abcdef", "efghij"), r);
  }
}
