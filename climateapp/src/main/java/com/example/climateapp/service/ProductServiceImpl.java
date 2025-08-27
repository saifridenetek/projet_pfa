package com.example.climateapp.service;

import com.example.climateapp.dto.PriceHistoryDTO;
import com.example.climateapp.entity.Product;
import com.example.climateapp.entity.ProductCaracteristiques;
import com.example.climateapp.entity.PriceHistory;
import com.example.climateapp.repository.ProductRepository;
import com.example.climateapp.repository.PriceHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository, PriceHistoryRepository priceHistoryRepository) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        return product.orElse(null);
    }

    @Override
    public List<PriceHistoryDTO> getPriceHistory(Integer id) {
        List<PriceHistory> priceHistories = priceHistoryRepository.findByProductId(id);
        return priceHistories.stream()
                .map(PriceHistoryDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> getCheapestProducts(int limit) {
        return productRepository.findCheapestProducts(limit);
    }

    @Override
    public List<Product> getFilteredProducts(String brand, Integer btu, String mode, Boolean inverter, String availability) {
        // Convert String parameters to enum types if they are not null
        ProductCaracteristiques.CoolingMode coolingModeEnum = null;
        if (mode != null && !mode.isEmpty()) {
            try {
                coolingModeEnum = ProductCaracteristiques.CoolingMode.valueOf(mode);
            } catch (IllegalArgumentException e) {
                // If the mode string doesn't match any enum value, leave it null (no filtering)
            }
        }
        
        Product.Disponibilite disponibiliteEnum = null;
        if (availability != null && !availability.isEmpty()) {
            try {
                disponibiliteEnum = Product.Disponibilite.valueOf(availability);
            } catch (IllegalArgumentException e) {
                // If the availability string doesn't match any enum value, leave it null (no filtering)
            }
        }
        
        return productRepository.findWithFilters(brand, btu, coolingModeEnum, inverter, disponibiliteEnum);
    }
}
