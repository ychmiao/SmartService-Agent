// 维护知识文件摘要与向量分块编号的映射。
package com.example.smartservice.mapper;

import com.example.smartservice.entity.KnowledgeDocumentRecord;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface KnowledgeDocumentMapper {
  @Select("SELECT * FROM knowledge_document WHERE source_path=#{path}")
  KnowledgeDocumentRecord find(String path);

  @Select("SELECT chunk_id FROM knowledge_chunk WHERE document_id=#{documentId}")
  List<String> chunkIds(Long documentId);

  @Delete("DELETE FROM knowledge_chunk WHERE document_id=#{documentId}")
  int deleteChunks(Long documentId);

  @Delete("DELETE FROM knowledge_document WHERE id=#{id}")
  int deleteDocument(Long id);

  @Insert(
      "INSERT INTO knowledge_document(source_path,content_hash,version) VALUES(#{path},#{hash},#{version})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insertHolder(Holder holder);

  @Insert(
      "INSERT INTO knowledge_chunk(document_id,chunk_id,chunk_index) VALUES(#{documentId},#{chunkId},#{index})")
  int insertChunk(
      @Param("documentId") Long documentId,
      @Param("chunkId") String chunkId,
      @Param("index") int index);

  class Holder {
    public Long id;
    public String path, hash, version;

    public Holder(String p, String h, String v) {
      path = p;
      hash = h;
      version = v;
    }

    public Long getId() {
      return id;
    }

    public void setId(Long id) {
      this.id = id;
    }

    public String getPath() {
      return path;
    }

    public String getHash() {
      return hash;
    }

    public String getVersion() {
      return version;
    }
  }
}
