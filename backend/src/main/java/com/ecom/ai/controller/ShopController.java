package com.ecom.ai.controller;

import com.ecom.ai.common.Result;
import com.ecom.ai.entity.KnowledgeDoc;
import com.ecom.ai.entity.Product;
import com.ecom.ai.entity.Shop;
import com.ecom.ai.service.ShopService;
import com.ecom.ai.service.UserContext;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 店铺 / 商品 / 知识库接口。
 */
@RestController
@RequestMapping("/api/shop")
public class ShopController {

    private final ShopService shopService;
    private final UserContext userContext;

    public ShopController(ShopService shopService, UserContext userContext) {
        this.shopService = shopService;
        this.userContext = userContext;
    }

    @GetMapping("/info")
    public Result<Shop> info() {
        return Result.ok(shopService.getShop(userContext.currentShopId()));
    }

    @GetMapping("/products")
    public Result<List<Product>> products() {
        return Result.ok(shopService.listProducts(userContext.currentShopId()));
    }

    @GetMapping("/knowledge")
    public Result<List<KnowledgeDoc>> knowledge() {
        return Result.ok(shopService.listKnowledge(userContext.currentShopId()));
    }

    /** 新增知识库文档（写入 DB 并索引到 RAG）。 */
    @PostMapping("/knowledge")
    public Result<KnowledgeDoc> addKnowledge(@RequestBody Map<String, Object> body) {
        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setShopId(userContext.currentShopId());
        doc.setTitle((String) body.getOrDefault("title", ""));
        doc.setContent((String) body.getOrDefault("content", ""));
        doc.setSource((String) body.get("source"));
        return Result.ok(shopService.addKnowledge(doc));
    }
}
