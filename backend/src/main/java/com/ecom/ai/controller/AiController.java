package com.ecom.ai.controller;

import com.ecom.ai.common.Result;
import com.ecom.ai.entity.ChatHistory;
import com.ecom.ai.service.AiService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 能力接口：文案生成、营销、情感、对话。
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    /** 商品文案生成。 */
    @PostMapping("/copy")
    public Result<JsonNode> copy(@RequestBody Map<String, Object> body) {
        String name = (String) body.getOrDefault("name", "");
        String category = (String) body.get("category");
        Double price = body.get("price") == null ? null : ((Number) body.get("price")).doubleValue();
        @SuppressWarnings("unchecked")
        List<String> features = (List<String>) body.get("features");
        String description = (String) body.get("description");
        return Result.ok(aiService.generateCopy(name, category, price, features, description));
    }

    /** 营销话术 & 获客策略。 */
    @PostMapping("/marketing")
    public Result<JsonNode> marketing(@RequestBody Map<String, Object> body) {
        String scenario = (String) body.getOrDefault("scenario", "通用");
        String productName = (String) body.get("product_name");
        return Result.ok(aiService.generateMarketing(scenario, productName));
    }

    /** 评价情感分析。 */
    @PostMapping("/sentiment")
    public Result<JsonNode> sentiment(@RequestBody Map<String, String> body) {
        return Result.ok(aiService.analyzeSentiment(body.getOrDefault("text", "")));
    }

    /** 经营对话问答（RAG 增强），自动保存对话记录。 */
    @PostMapping("/chat")
    public Result<JsonNode> chat(@RequestBody Map<String, Object> body) {
        String question = (String) body.getOrDefault("question", "");
        Object history = body.get("history");
        return Result.ok(aiService.chat(question, history));
    }

    /** 查询当前用户最近的对话记录。 */
    @GetMapping("/chat/history")
    public Result<List<ChatHistory>> chatHistory() {
        return Result.ok(aiService.getRecentChats());
    }

    /** 清空当前用户的对话记录。 */
    @DeleteMapping("/chat/history")
    public Result<Void> clearChatHistory() {
        aiService.clearChats();
        return Result.ok(null);
    }
}
