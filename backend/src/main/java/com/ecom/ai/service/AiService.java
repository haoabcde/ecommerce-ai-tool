package com.ecom.ai.service;

import com.ecom.ai.ai.AiServiceClient;
import com.ecom.ai.entity.ChatHistory;
import com.ecom.ai.entity.KnowledgeDoc;
import com.ecom.ai.repository.ChatHistoryRepository;
import com.ecom.ai.repository.KnowledgeDocRepository;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 业务服务：编排文案、营销、情感、知识库索引、对话。
 * 启动时自动把已有知识库文档索引进 RAG 向量库。
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private final AiServiceClient client;
    private final KnowledgeDocRepository knowledgeRepository;
    private final ChatHistoryRepository chatHistoryRepository;
    private final UserContext userContext;

    public AiService(AiServiceClient client,
                     KnowledgeDocRepository knowledgeRepository,
                     ChatHistoryRepository chatHistoryRepository,
                     UserContext userContext) {
        this.client = client;
        this.knowledgeRepository = knowledgeRepository;
        this.chatHistoryRepository = chatHistoryRepository;
        this.userContext = userContext;
    }

    @PostConstruct
    public void indexExistingKnowledge() {
        try {
            List<KnowledgeDoc> docs = knowledgeRepository.findAll();
            for (KnowledgeDoc doc : docs) {
                client.indexKnowledge(doc.getId(), doc.getTitle(), doc.getContent());
            }
            log.info("已向 AI 微服务索引 {} 篇知识库文档", docs.size());
        } catch (Exception e) {
            log.warn("启动时索引知识库失败（AI 微服务可能未启动）：{}", e.getMessage());
        }
    }

    public JsonNode generateCopy(String name, String category, Double price,
                                 List<String> features, String description) {
        var body = new HashMap<String, Object>();
        body.put("name", name);
        body.put("category", category);
        body.put("price", price);
        body.put("features", features);
        body.put("description", description);
        return extractData(client.generateCopy(body));
    }

    public JsonNode generateMarketing(String scenario, String productName) {
        return extractData(client.generateMarketing(scenario, productName));
    }

    public JsonNode analyzeSentiment(String text) {
        return extractData(client.analyzeSentiment(text));
    }

    /**
     * 经营对话问答（RAG 增强），同时持久化对话记录。
     */
    @Transactional
    public JsonNode chat(String question, Object history) {
        Long userId = userContext.currentUser() != null ? userContext.currentUser().getId() : 0L;
        Long shopId = userContext.currentShopId();

        // 保存用户消息
        saveChat(userId, shopId, "user", question);

        // 调用 AI 微服务
        JsonNode result = extractData(client.chat(question, history));

        // 保存 AI 回复
        String answer = result.has("answer") ? result.get("answer").asText() : result.toString();
        saveChat(userId, shopId, "assistant", answer);

        return result;
    }

    /** 查询当前用户最近的对话记录。 */
    public List<ChatHistory> getRecentChats() {
        Long userId = userContext.currentUser() != null ? userContext.currentUser().getId() : 0L;
        Long shopId = userContext.currentShopId();
        List<ChatHistory> list = chatHistoryRepository.findTop50ByUserIdAndShopIdOrderByIdDesc(userId, shopId);
        // 反转为时间正序
        List<ChatHistory> reversed = new ArrayList<>(list);
        java.util.Collections.reverse(reversed);
        return reversed;
    }

    /** 清空当前用户的对话记录。 */
    @Transactional
    public void clearChats() {
        Long userId = userContext.currentUser() != null ? userContext.currentUser().getId() : 0L;
        Long shopId = userContext.currentShopId();
        chatHistoryRepository.deleteByUserIdAndShopId(userId, shopId);
    }

    /** 索引单篇知识库文档到 RAG 向量库。 */
    public JsonNode indexKnowledge(KnowledgeDoc doc) {
        return client.indexKnowledge(doc.getId(), doc.getTitle(), doc.getContent());
    }

    private void saveChat(Long userId, Long shopId, String role, String content) {
        try {
            ChatHistory ch = new ChatHistory();
            ch.setUserId(userId);
            ch.setShopId(shopId);
            ch.setRole(role);
            ch.setContent(content);
            chatHistoryRepository.save(ch);
        } catch (Exception e) {
            log.warn("保存对话记录失败：{}", e.getMessage());
        }
    }

    /** 提取 AI 微服务响应中的 data 字段，避免双重包装。 */
    private JsonNode extractData(JsonNode response) {
        if (response != null && response.has("data")) {
            return response.get("data");
        }
        return response;
    }
}
