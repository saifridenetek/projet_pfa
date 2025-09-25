package com.example.climateapp.dto;

import com.example.climateapp.entity.PriceAlerts;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PriceAlertDTO {
    private Integer id;
    private String email;
    private Integer productId;
    private String productDescription;
    private Double targetPrice;
    private Boolean isActive;
    private LocalDateTime createdAt;

    public static PriceAlertDTO fromEntity(PriceAlerts entity) {
        PriceAlertDTO dto = new PriceAlertDTO();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setProductId(entity.getProduct().getId());
        dto.setProductDescription(entity.getProduct().getDescription());
        dto.setTargetPrice(entity.getTargetPrice());
        dto.setIsActive(entity.getIsActive());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
