package com.example.climateapp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "price_history")
@Getter
@Setter
public class PriceHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({"caracteristiques", "priceHistories", "priceAlerts"})
    private Product product;

    @Column(name = "price_before_discount")
    private Double priceBeforeDiscount;

    @Column(name = "final_price", nullable = false)
    private Double finalPrice;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;
}
