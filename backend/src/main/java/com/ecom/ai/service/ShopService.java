package com.ecom.ai.service;

import com.ecom.ai.entity.KnowledgeDoc;
import com.ecom.ai.entity.Product;
import com.ecom.ai.entity.Shop;
import com.ecom.ai.repository.KnowledgeDocRepository;
import com.ecom.ai.repository.ProductRepository;
import com.ecom.ai.repository.ShopRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 店铺 / 商品 / 知识库的简单 CRUD。
 */
@Service
public class ShopService {

    private final ShopRepository shopRepository;
    private final ProductRepository productRepository;
    private final KnowledgeDocRepository knowledgeRepository;
    private final AiService aiService;

    public ShopService(ShopRepository shopRepository,
                       ProductRepository productRepository,
                       KnowledgeDocRepository knowledgeRepository,
                       AiService aiService) {
        this.shopRepository = shopRepository;
        this.productRepository = productRepository;
        this.knowledgeRepository = knowledgeRepository;
        this.aiService = aiService;
    }

    public Shop getShop(Long id) {
        return shopRepository.findById(id).orElse(null);
    }

    public List<Product> listProducts(Long shopId) {
        return productRepository.findByShopId(shopId);
    }

    public List<KnowledgeDoc> listKnowledge(Long shopId) {
        return knowledgeRepository.findByShopIdOrShopIdIsNull(shopId);
    }

    /** 新增知识库文档并立即索引进 RAG 向量库。 */
    public KnowledgeDoc addKnowledge(KnowledgeDoc doc) {
        KnowledgeDoc saved = knowledgeRepository.save(doc);
        aiService.indexKnowledge(saved);
        return saved;
    }
}
