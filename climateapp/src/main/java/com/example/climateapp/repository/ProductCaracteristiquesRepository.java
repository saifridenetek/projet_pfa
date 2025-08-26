package com.example.climateapp.repository;

import com.example.climateapp.entity.ProductCaracteristiques;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductCaracteristiquesRepository extends JpaRepository<ProductCaracteristiques, Integer> {
}
