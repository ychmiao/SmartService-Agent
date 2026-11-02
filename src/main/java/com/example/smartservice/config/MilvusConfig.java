// 向量库连接和索引参数由应用配置交给 Spring AI 自动装配。
package com.example.smartservice.config;

import org.springframework.context.annotation.Configuration;

/** MilvusVectorStore 由 Spring AI 1.1.8 starter 自动配置；属性集中在 application.yml。 */
@Configuration
public class MilvusConfig {}
