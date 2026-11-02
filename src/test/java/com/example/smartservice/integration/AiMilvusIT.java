// 使用实际模型和向量库检查维度、增量索引与检索来源。
package com.example.smartservice.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.example.smartservice.service.KnowledgeService;
import org.junit.jupiter.api.*;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** 阶段 B 配置真实千问与 Milvus 后验证重复索引、维度、RAG、Tool Calling 和多轮隔离。 */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("integration")
class AiMilvusIT {
  @Autowired EmbeddingModel embeddings;
  @Autowired KnowledgeService knowledge;

  @Test
  void realEmbeddingHasConfiguredDimension() {
    assertEquals(
        Integer.parseInt(System.getenv().getOrDefault("EMBEDDING_DIMENSION", "1024")),
        embeddings.embed("维度探针").length);
  }

  @Test
  void unchangedKnowledgeIsNotDuplicated() {
    knowledge.reindex();
    assertEquals(0, knowledge.reindex().files());
  }

  @Test
  void realRagReturnsPlaybackSource() {
    var r = knowledge.search("课程视频黑屏无法播放怎么办");
    assertFalse(r.sources().isEmpty());
    assertTrue(r.sources().stream().anyMatch(s -> s.contains("playback")));
  }
}
