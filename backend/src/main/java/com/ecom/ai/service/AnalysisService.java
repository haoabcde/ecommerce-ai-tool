package com.ecom.ai.service;

import com.ecom.ai.entity.*;
import com.ecom.ai.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 数据分析服务：订单、流量、评价的聚合统计。
 */
@Service
public class AnalysisService {

    private final OrdersRepository ordersRepository;
    private final TrafficDailyRepository trafficRepository;
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public AnalysisService(OrdersRepository ordersRepository,
                           TrafficDailyRepository trafficRepository,
                           ReviewRepository reviewRepository,
                           ProductRepository productRepository) {
        this.ordersRepository = ordersRepository;
        this.trafficRepository = trafficRepository;
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    // ----------------------------------------------------------
    // 订单分析
    // ----------------------------------------------------------
    public Map<String, Object> orderAnalysis(Long shopId, int days) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(days);

        List<Orders> orders = ordersRepository.findByShopIdAndCreateTimeBetween(shopId, start, end);

        int orderCount = orders.size();
        BigDecimal revenue = orders.stream().map(Orders::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgAmount = orderCount == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(orderCount), 2, java.math.RoundingMode.HALF_UP);

        // 按日期聚合（销售趋势）
        Map<String, DailyStat> byDate = new TreeMap<>();
        for (Orders o : orders) {
            String day = o.getCreateTime().toLocalDate().toString();
            DailyStat s = byDate.computeIfAbsent(day, k -> new DailyStat());
            s.orders += 1;
            s.revenue = s.revenue.add(o.getAmount());
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        byDate.forEach((day, s) -> trend.add(Map.of("date", day, "orders", s.orders, "revenue", s.revenue)));

        // 热销商品
        List<Object[]> rows = ordersRepository.aggregateByProduct(shopId, start, end);
        Map<Long, String> productName = new HashMap<>();
        productRepository.findByShopId(shopId).forEach(p -> productName.put(p.getId(), p.getName()));
        List<Map<String, Object>> topProducts = new ArrayList<>();
        for (Object[] row : rows) {
            Long pid = ((Number) row[0]).longValue();
            topProducts.add(Map.of(
                    "productId", pid,
                    "name", productName.getOrDefault(pid, "商品" + pid),
                    "quantity", ((Number) row[1]).intValue(),
                    "amount", row[2]));
        }

        return Map.of(
                "orderCount", orderCount,
                "revenue", revenue,
                "avgAmount", avgAmount,
                "trend", trend,
                "topProducts", topProducts);
    }

    // ----------------------------------------------------------
    // 流量分析
    // ----------------------------------------------------------
    public Map<String, Object> trafficAnalysis(Long shopId, int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days);

        List<TrafficDaily> rows = trafficRepository
                .findByShopIdAndStatDateBetweenOrderByStatDateAsc(shopId, start, end);

        int totalPv = rows.stream().mapToInt(TrafficDaily::getPv).sum();
        int totalUv = rows.stream().mapToInt(TrafficDaily::getUv).sum();
        int totalOrders = rows.stream().mapToInt(TrafficDaily::getOrders).sum();
        double conversion = totalUv == 0 ? 0 : totalOrders * 100.0 / totalUv;

        List<Map<String, Object>> trend = new ArrayList<>();
        for (TrafficDaily t : rows) {
            double conv = t.getUv() == 0 ? 0 : t.getOrders() * 100.0 / t.getUv();
            trend.add(Map.of(
                    "date", t.getStatDate().toString(),
                    "pv", t.getPv(),
                    "uv", t.getUv(),
                    "conversion", Math.round(conv * 100) / 100.0));
        }

        // 流量来源占比（基于订单来源代理）
        LocalDateTime endT = LocalDateTime.now();
        LocalDateTime startT = endT.minusDays(days);
        List<Object[]> srcRows = ordersRepository.aggregateBySource(shopId, startT, endT);
        List<Map<String, Object>> sourceDist = new ArrayList<>();
        for (Object[] row : srcRows) {
            sourceDist.add(Map.of(
                    "source", row[0] == null ? "UNKNOWN" : row[0].toString(),
                    "orders", ((Number) row[1]).intValue()));
        }

        return Map.of(
                "totalPv", totalPv,
                "totalUv", totalUv,
                "conversion", Math.round(conversion * 100) / 100.0,
                "trend", trend,
                "sourceDist", sourceDist);
    }

    // ----------------------------------------------------------
    // 评价分析
    // ----------------------------------------------------------
    public Map<String, Object> reviewAnalysis(Long shopId) {
        List<Review> reviews = reviewRepository.findByShopId(shopId);
        int total = reviews.size();
        int good = (int) reviews.stream().filter(r -> r.getRating() >= 4).count();
        int mid = (int) reviews.stream().filter(r -> r.getRating() == 3).count();
        int bad = (int) reviews.stream().filter(r -> r.getRating() <= 2).count();
        double avg = total == 0 ? 0
                : reviews.stream().mapToInt(Review::getRating).average().orElse(0);

        // 评分分布
        Map<Integer, Long> dist = new TreeMap<>();
        for (Review r : reviews) {
            dist.merge(r.getRating(), 1L, Long::sum);
        }
        List<Map<String, Object>> distribution = new ArrayList<>();
        dist.forEach((star, cnt) -> distribution.add(Map.of("star", star, "count", cnt)));

        // 评价列表（最近的在前）
        List<Map<String, Object>> list = new ArrayList<>();
        reviews.stream().sorted(Comparator.comparing(Review::getCreateTime).reversed())
                .forEach(r -> list.add(Map.of(
                        "id", r.getId(),
                        "productId", r.getProductId(),
                        "userName", r.getUserName() == null ? "" : r.getUserName(),
                        "rating", r.getRating(),
                        "content", r.getContent(),
                        "createTime", r.getCreateTime().toString())));

        return Map.of(
                "total", total,
                "goodRate", total == 0 ? 0 : Math.round(good * 10000.0 / total) / 100.0,
                "avgRating", Math.round(avg * 100) / 100.0,
                "sentimentCount", Map.of("positive", good, "neutral", mid, "negative", bad),
                "distribution", distribution,
                "list", list);
    }

    /** 日期聚合临时结构。 */
    private static class DailyStat {
        int orders = 0;
        BigDecimal revenue = BigDecimal.ZERO;
    }
}
