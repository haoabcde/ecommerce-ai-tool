package com.ecom.ai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "user_name")
    private String userName;

    @Column(nullable = false)
    private Integer rating;

    @Column(nullable = false, length = 1024)
    private String content;

    @Column(name = "create_time", insertable = false, updatable = false)
    private LocalDateTime createTime;
}
