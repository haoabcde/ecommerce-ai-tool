package com.ecom.ai.repository;

import com.ecom.ai.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    /** 查询指定用户最近的对话记录（按时间正序）。 */
    List<ChatHistory> findTop50ByUserIdAndShopIdOrderByIdDesc(Long userId, Long shopId);

    /** 清空指定用户的对话记录。 */
    void deleteByUserIdAndShopId(Long userId, Long shopId);
}
