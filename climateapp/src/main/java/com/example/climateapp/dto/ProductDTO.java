package com.example.climateapp.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ProductDTO {
    private Integer id;
    private String source;
    private String productId;
    private String referenceProduit;
    private String url;
    private String description;
    private String disponibilite;
    private Integer warrantyYears;
    private String color;
    private String mainImageUrl;
    private LocalDateTime scrapingDate;
    private LocalDateTime createdAt;
    private Double currentPrice;
    private ProductCaracteristiquesDTO caracteristiques;
}
