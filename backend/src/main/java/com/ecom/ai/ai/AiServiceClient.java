package com.ecom.ai.ai;

import com.ecom.ai.config.AiServiceProperties;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * AI 网关：将请求转发至 Python FastAPI 微服务。
 *
 * <p>Spring Boot 不直接拼接 Prompt，而是统一经由此客户端调用 Python 服务，
 * 严格符合"Python 负责大模型 / Prompt / RAG"的职责划分。</p>
 */
@Component
public class AiServiceClient {

    private final AiServiceProperties props;
    private final RestTemplate restTemplate;

    public AiServiceClient(AiServiceProperties props) {
        this.props = props;
        this.restTemplate = new RestTemplate();
    }

    /** 商品文案生成。 */
    public JsonNode generateCopy(Map<String, Object> product) {
        return post("/ai/copy", product);
    }

    /** 营销话术 & 获客策略。 */
    public JsonNode generateMarketing(String scenario, String productName) {
        return post("/ai/marketing", Map.of("scenario", scenario, "product_name", productName));
    }

    /** 评价情感分析。 */
    public JsonNode analyzeSentiment(String text) {
        return post("/ai/sentiment", Map.of("text", text));
    }

    /** 索引知识库文档（RAG）。 */
    public JsonNode indexKnowledge(Long docId, String title, String content) {
        return post("/ai/knowledge", Map.of("doc_id", docId, "title", title, "content", content));
    }

    /** 经营对话问答（RAG 增强）。 */
    public JsonNode chat(String question, Object history) {
        return post("/ai/chat", Map.of("question", question, "history", history));
    }

    private JsonNode post(String path, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        return restTemplate.postForObject(props.getBaseUrl() + path, entity, JsonNode.class);
    }
}
