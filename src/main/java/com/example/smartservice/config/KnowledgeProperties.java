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
