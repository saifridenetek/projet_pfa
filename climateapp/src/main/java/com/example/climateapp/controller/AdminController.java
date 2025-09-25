package com.example.climateapp.controller;

import com.example.climateapp.entity.PriceHistory;
import com.example.climateapp.entity.Product;
import com.example.climateapp.repository.PriceHistoryRepository;
import com.example.climateapp.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;

    @Autowired
    public AdminController(ProductRepository productRepository, PriceHistoryRepository priceHistoryRepository) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @PostMapping("/update-price/{productId}")
    public ResponseEntity<String> updatePrice(
            @PathVariable Integer productId,
            @RequestBody Map<String, Double> priceData) {
        
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

            Double newPrice = priceData.get("newPrice");
            Double oldPrice = priceData.get("oldPrice");

            if (newPrice == null) {
                return ResponseEntity.badRequest().body("Prix manquant");
            }

            // Créer un nouveau prix historique avec le prix corrigé
            PriceHistory newPriceHistory = new PriceHistory();
            newPriceHistory.setProduct(product);
            newPriceHistory.setFinalPrice(newPrice);
            newPriceHistory.setPriceBeforeDiscount(oldPrice);
            newPriceHistory.setRecordedAt(LocalDateTime.now());

            priceHistoryRepository.save(newPriceHistory);

            return ResponseEntity.ok("Prix mis à jour avec succès: " + oldPrice + " -> " + newPrice);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Erreur lors de la mise à jour: " + e.getMessage());
        }
    }

    @GetMapping("/mytek-products")
    public List<Product> getMytekProducts() {
        return productRepository.findBySource("mytek");
    }

    @PostMapping("/bulk-price-update")
    public ResponseEntity<String> bulkUpdatePrices(@RequestBody List<Map<String, Object>> updates) {
        try {
            for (Map<String, Object> update : updates) {
                Integer productId = (Integer) update.get("productId");
                Double newPrice = ((Number) update.get("newPrice")).doubleValue();
                Double oldPrice = update.get("oldPrice") != null ? 
                    ((Number) update.get("oldPrice")).doubleValue() : null;

                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Produit non trouvé: " + productId));

                PriceHistory newPriceHistory = new PriceHistory();
                newPriceHistory.setProduct(product);
                newPriceHistory.setFinalPrice(newPrice);
                newPriceHistory.setPriceBeforeDiscount(oldPrice);
                newPriceHistory.setRecordedAt(LocalDateTime.now());

                priceHistoryRepository.save(newPriceHistory);
            }

            return ResponseEntity.ok("Prix mis à jour en masse: " + updates.size() + " produits");

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Erreur lors de la mise à jour en masse: " + e.getMessage());
        }
    }
}
