package com.ecom.ai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "traffic_daily")
public class TrafficDaily {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(nullable = false)
    private Integer pv;

    @Column(nullable = false)
    private Integer uv;

    @Column(nullable = false)
    private Integer orders;

    @Column(name = "create_time", insertable = false, updatable = false)
    private LocalDateTime createTime;
}
