package com.example.climateapp.controller;

import com.example.climateapp.entity.PriceAlerts;
import com.example.climateapp.repository.PriceAlertsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class PriceAlertsController {
    
    private final PriceAlertsRepository priceAlertsRepository;

    @Autowired
    public PriceAlertsController(PriceAlertsRepository priceAlertsRepository) {
        this.priceAlertsRepository = priceAlertsRepository;
    }

    @PostMapping
    public PriceAlerts createAlert(@RequestBody PriceAlerts alert) {
        alert.setCreatedAt(LocalDateTime.now());
        alert.setIsActive(true);
        return priceAlertsRepository.save(alert);
    }

    @GetMapping
    public List<PriceAlerts> getAlertsByEmail(@RequestParam String email) {
        return priceAlertsRepository.findByEmailAndIsActive(email, true);
    }
}
