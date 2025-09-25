package com.example.climateapp.service;

import com.example.climateapp.dto.PriceHistoryDTO;
import com.example.climateapp.entity.Product;
import com.example.climateapp.entity.ProductCaracteristiques;
import com.example.climateapp.entity.PriceHistory;
import com.example.climateapp.repository.ProductRepository;
import com.example.climateapp.repository.PriceHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        // Get all products and calculate their best prices
        List<Product> allProducts = productRepository.findAll();
        
        return allProducts.stream()
            .collect(Collectors.toMap(
                product -> product.getCaracteristiques().getBrand() + "-" + product.getCaracteristiques().getBtu(),
                product -> product,
                (existing, replacement) -> {
                    // Keep the product with the best price
                    Double existingPrice = getBestPrice(existing.getId());
                    Double replacementPrice = getBestPrice(replacement.getId());
                    return (existingPrice != null && replacementPrice != null && existingPrice <= replacementPrice) 
                        ? existing : replacement;
                }
            ))
            .values()
            .stream()
            .sorted((p1, p2) -> {
                Double price1 = getBestPrice(p1.getId());
                Double price2 = getBestPrice(p2.getId());
                if (price1 == null) price1 = p1.getCurrentPrice() != null ? p1.getCurrentPrice().doubleValue() : Double.MAX_VALUE;
                if (price2 == null) price2 = p2.getCurrentPrice() != null ? p2.getCurrentPrice().doubleValue() : Double.MAX_VALUE;
                return price1.compareTo(price2);
            })
            .limit(limit)
            .collect(Collectors.toList());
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

    @Override
    public Double getCurrentPrice(Integer productId) {
        // Récupérer le prix le plus récent depuis price_history
        List<PriceHistory> priceHistories = priceHistoryRepository.findByProductIdOrderByRecordedAtDesc(productId);
        if (!priceHistories.isEmpty()) {
            return priceHistories.get(0).getFinalPrice();
        }
        // Si aucun historique de prix, retourner un prix par défaut
        return 0.0;
    }

    public Double getBestPrice(Integer productId) {
        // Récupérer tous les prix pour les produits similaires
        Map<String, Double> pricesBySource = getCurrentPricesBySource(productId);
        
        if (pricesBySource.isEmpty()) {
            return getCurrentPrice(productId);
        }
        
        // Retourner le prix le plus bas parmi tous les sites
        return pricesBySource.values().stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(getCurrentPrice(productId));
    }

    public Product getBestPriceProduct(Integer productId) {
        // Récupérer le produit pour ses caractéristiques
        Product originalProduct = getProductById(productId);
        if (originalProduct == null || originalProduct.getCaracteristiques() == null) {
            return originalProduct;
        }
        
        // Récupérer les prix par source
        Map<String, Double> pricesBySource = getCurrentPricesBySource(productId);
        
        if (pricesBySource.isEmpty()) {
            return originalProduct;
        }
        
        // Trouver la source avec le meilleur prix
        String bestPriceSource = pricesBySource.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(originalProduct.getSource());
        
        // Si le meilleur prix vient du produit original, retourner le produit original
        if (bestPriceSource.equals(originalProduct.getSource())) {
            return originalProduct;
        }
        
        // Sinon, chercher le produit de la source avec le meilleur prix
        String brand = originalProduct.getCaracteristiques().getBrand();
        Integer btu = originalProduct.getCaracteristiques().getBtu();
        
        List<Product> similarProducts = productRepository.findSimilarProducts(brand, btu);
        
        return similarProducts.stream()
                .filter(p -> p.getSource().equals(bestPriceSource))
                .findFirst()
                .orElse(originalProduct);
    }

    @Override
    public Map<String, Double> getCurrentPricesBySource(Integer productId) {
        // Récupérer le produit pour ses caractéristiques
        Product product = getProductById(productId);
        if (product == null || product.getCaracteristiques() == null) {
            return new HashMap<>();
        }
        
        Map<String, Double> pricesBySource = new HashMap<>();
        
        // Récupérer les caractéristiques du produit actuel
        String brand = product.getCaracteristiques().getBrand();
        Integer btu = product.getCaracteristiques().getBtu();
        
        // Chercher des produits similaires (même marque + BTU) sur différents sites
        List<Product> similarProducts = productRepository.findSimilarProducts(brand, btu);
        
        // Grouper par source et récupérer le prix le plus récent pour chaque source
        for (Product similarProduct : similarProducts) {
            String source = similarProduct.getSource();
            if (!pricesBySource.containsKey(source)) {
                Double price = getCurrentPrice(similarProduct.getId());
                if (price > 0) {
                    pricesBySource.put(source, price);
                }
            }
        }
        
        return pricesBySource;
    }
}
