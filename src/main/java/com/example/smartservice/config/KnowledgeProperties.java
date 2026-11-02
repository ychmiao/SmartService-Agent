// 将配置文件中的分块大小、检索阈值及向量维度绑定为参数。
package com.example.smartservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.knowledge")
public record KnowledgeProperties(
    String location,
    int chunkSize,
    int chunkOverlap,
    int topK,
    double similarityThreshold,
    int embeddingDimension) {}
