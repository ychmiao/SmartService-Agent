// 把检索结果交给模型，同时记录命中的文档来源供前端展示。
package com.example.smartservice.agent.tools;

import com.example.smartservice.agent.AgentExecutionTrace;
import com.example.smartservice.dto.response.KnowledgeSearchResult;
import com.example.smartservice.service.KnowledgeService;
import org.slf4j.*;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeTools {
  private static final Logger log = LoggerFactory.getLogger(KnowledgeTools.class);
  private final KnowledgeService service;

  public KnowledgeTools(KnowledgeService s) {
    service = s;
  }

  @Tool(description = "从 Milvus 企业售后知识库语义检索退款、播放、登录、支付、有效期、购买、工单或技术支持规则")
  public KnowledgeSearchResult searchKnowledge(
      @ToolParam(description = "清晰、完整的售后问题") String query, ToolContext ignored) {
    if (query == null || query.isBlank() || query.length() > 500)
      throw new IllegalArgumentException("检索问题长度不合法");
    long t = System.nanoTime();
    try {
      AgentExecutionTrace.current().tool("searchKnowledge");
      KnowledgeSearchResult r = service.search(query);
      AgentExecutionTrace.current().sources(r.sources());
      return r;
    } catch (RuntimeException e) {
      log.warn("knowledge tool failed message={}", e.getMessage());
      throw new IllegalStateException("知识检索暂不可用");
    } finally {
      log.info("tool=searchKnowledge elapsedMs={}", (System.nanoTime() - t) / 1_000_000);
    }
  }
}
