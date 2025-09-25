package com.example.climateapp.repository;

import com.example.climateapp.entity.PriceAlerts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceAlertsRepository extends JpaRepository<PriceAlerts, Integer> {
    List<PriceAlerts> findByEmailAndIsActive(String email, Boolean isActive);
    List<PriceAlerts> findByIsActive(Boolean isActive);
}
