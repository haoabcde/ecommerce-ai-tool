package com.ecom.ai.repository;

import com.ecom.ai.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    /** 某店铺指定时间范围的订单。 */
    List<Orders> findByShopIdAndCreateTimeBetween(Long shopId, LocalDateTime start, LocalDateTime end);

    /** 按商品聚合销量与销售额（用于热销商品分析）。 */
    @Query("""
        select o.productId, sum(o.quantity), sum(o.amount)
        from Orders o
        where o.shopId = :shopId and o.createTime between :start and :end
        group by o.productId
        order by sum(o.quantity) desc
        """)
    List<Object[]> aggregateByProduct(@Param("shopId") Long shopId,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    /** 按流量来源聚合（来源占比）。 */
    @Query("""
        select o.source, count(o), sum(o.amount)
        from Orders o
        where o.shopId = :shopId and o.createTime between :start and :end
        group by o.source
        """)
    List<Object[]> aggregateBySource(@Param("shopId") Long shopId,
                                     @Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);
}
