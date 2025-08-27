package com.example.climateapp.service;

import com.example.climateapp.dto.PriceHistoryDTO;
import com.example.climateapp.entity.Product;

import java.util.List;

public interface ProductService {
    List<Product> getAllProducts();
    Product getProductById(Integer id);
    List<PriceHistoryDTO> getPriceHistory(Integer id);
    List<Product> getCheapestProducts(int limit);
    List<Product> getFilteredProducts(String brand, Integer btu, String mode, Boolean inverter, String availability);
}
