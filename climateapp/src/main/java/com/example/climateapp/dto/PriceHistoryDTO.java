package com.example.climateapp.dto;

import com.example.climateapp.entity.PriceHistory;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PriceHistoryDTO {
    private Integer id;
    private Integer productId;
    private String productSource;
    private Double priceBeforeDiscount;
    private Double finalPrice;
    private LocalDateTime recordedAt;

    public PriceHistoryDTO() {}

    public PriceHistoryDTO(PriceHistory priceHistory) {
        this.id = priceHistory.getId();
        this.productId = priceHistory.getProduct().getId();
        this.productSource = priceHistory.getProduct().getSource();
        this.priceBeforeDiscount = priceHistory.getPriceBeforeDiscount();
        this.finalPrice = priceHistory.getFinalPrice();
        this.recordedAt = priceHistory.getRecordedAt();
    }
}
