// 按内容摘要增量索引知识文件，并把语义检索结果整理为带来源的上下文。
package com.example.smartservice.service.impl;

import com.example.smartservice.config.KnowledgeProperties;
import com.example.smartservice.dto.response.*;
import com.example.smartservice.entity.KnowledgeDocumentRecord;
import com.example.smartservice.exception.BusinessException;
import com.example.smartservice.mapper.KnowledgeDocumentMapper;
import com.example.smartservice.service.KnowledgeService;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.slf4j.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.*;
import org.springframework.core.io.*;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KnowledgeServiceImpl implements KnowledgeService {
  private static final Logger log = LoggerFactory.getLogger(KnowledgeServiceImpl.class);
  private final VectorStore store;
  private final EmbeddingModel embedding;
  private final KnowledgeDocumentMapper mapper;
  private final KnowledgeProperties props;

  public KnowledgeServiceImpl(
      VectorStore s, EmbeddingModel e, KnowledgeDocumentMapper m, KnowledgeProperties p) {
    store = s;
    embedding = e;
    mapper = m;
    props = p;
  }

  public KnowledgeSearchResult search(String query) {
    long t = System.nanoTime();
    try {
      List<Document> docs =
          store.similaritySearch(
              SearchRequest.builder()
                  .query(query)
                  .topK(props.topK())
                  .similarityThreshold(props.similarityThreshold())
                  .build());
      if (docs == null || docs.isEmpty()) return KnowledgeSearchResult.empty();
      StringBuilder c = new StringBuilder();
      LinkedHashSet<String> sources = new LinkedHashSet<>();
      for (Document d : docs) {
        String source = String.valueOf(d.getMetadata().getOrDefault("source", "unknown"));
        sources.add(source);
        c.append("[来源: ").append(source).append("]\n").append(d.getText()).append("\n\n");
      }
      return new KnowledgeSearchResult(c.toString(), List.copyOf(sources));
    } catch (Exception e) {
      log.error("Milvus search failed", e);
      throw new BusinessException("RAG_UNAVAILABLE", "知识库暂不可用", HttpStatus.SERVICE_UNAVAILABLE);
    } finally {
      log.info("rag elapsedMs={}", (System.nanoTime() - t) / 1_000_000);
    }
  }

  @Transactional
  public ReindexResult reindex() {
    validateDimension();
    int files = 0, chunks = 0;
    String version = java.time.Instant.now().toString();
    try {
      Resource[] resources =
          new PathMatchingResourcePatternResolver().getResources(props.location());
      for (Resource r : resources) {
        if (!r.isReadable()) continue;
        String text =
            new String(r.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .replace("\r\n", "\n")
                .trim();
        String source = Objects.requireNonNullElse(r.getFilename(), r.getDescription());
        String hash = hash(text);
        KnowledgeDocumentRecord old = mapper.find(source);
        if (old != null && old.contentHash().equals(hash)) continue;
        if (old != null) {
          List<String> ids = mapper.chunkIds(old.id());
          if (!ids.isEmpty()) store.delete(ids);
          mapper.deleteChunks(old.id());
          mapper.deleteDocument(old.id());
        }
        List<String> parts = chunk(text, props.chunkSize(), props.chunkOverlap());
        KnowledgeDocumentMapper.Holder h =
            new KnowledgeDocumentMapper.Holder(source, hash, version);
        mapper.insertHolder(h);
        List<Document> docs = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
          // Spring AI Milvus schema limits doc_id to fewer than 64 characters.
          // A 32-character prefix remains stable and has ample collision resistance for this
          // corpus.
          String id = hash(source + ":" + hash + ":" + i).substring(0, 32);
          docs.add(
              Document.builder()
                  .id(id)
                  .text(parts.get(i))
                  .metadata(
                      Map.of("source", source, "version", version, "chunk", i, "contentHash", hash))
                  .build());
          mapper.insertChunk(h.id, id, i);
        }
        store.add(docs);
        files++;
        chunks += docs.size();
      }
      return new ReindexResult(files, chunks, version);
    } catch (IOException e) {
      throw new BusinessException(
          "KNOWLEDGE_READ_ERROR", "知识文件读取失败", HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  private void validateDimension() {
    int actual = embedding.embed("dimension probe").length;
    if (actual != props.embeddingDimension())
      throw new BusinessException(
          "EMBEDDING_DIMENSION_MISMATCH",
          "Embedding 维度配置为 " + props.embeddingDimension() + "，实际为 " + actual,
          HttpStatus.SERVICE_UNAVAILABLE);
  }

  public static List<String> chunk(String text, int size, int overlap) {
    if (size <= overlap || overlap < 0) throw new IllegalArgumentException("invalid chunk config");
    List<String> out = new ArrayList<>();
    for (int start = 0; start < text.length(); start += size - overlap) {
      int end = Math.min(text.length(), start + size);
      out.add(text.substring(start, end));
      if (end == text.length()) break;
    }
    return out;
  }

  private static String hash(String v) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(v.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
