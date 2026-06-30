package com.ecom.ai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "shop")
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    private String category;

    private String description;

    @Column(name = "established_at")
    private LocalDate establishedAt;

    @Column(name = "create_time", insertable = false, updatable = false)
    private LocalDateTime createTime;
}
