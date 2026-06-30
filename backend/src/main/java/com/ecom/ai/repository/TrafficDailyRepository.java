package com.ecom.ai.repository;

import com.ecom.ai.entity.TrafficDaily;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TrafficDailyRepository extends JpaRepository<TrafficDaily, Long> {
    List<TrafficDaily> findByShopIdAndStatDateBetweenOrderByStatDateAsc(Long shopId, LocalDate start, LocalDate end);
}
