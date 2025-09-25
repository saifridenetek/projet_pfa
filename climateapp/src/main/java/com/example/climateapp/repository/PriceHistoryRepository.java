package com.example.climateapp.repository;

import com.example.climateapp.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Integer> {
    List<PriceHistory> findByProductId(Integer productId);
    List<PriceHistory> findByProductIdOrderByRecordedAtDesc(Integer productId);
}
