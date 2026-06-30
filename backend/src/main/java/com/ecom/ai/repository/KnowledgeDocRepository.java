package com.ecom.ai.repository;

import com.ecom.ai.entity.KnowledgeDoc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeDocRepository extends JpaRepository<KnowledgeDoc, Long> {
    List<KnowledgeDoc> findByShopIdOrShopIdIsNull(Long shopId);
}
