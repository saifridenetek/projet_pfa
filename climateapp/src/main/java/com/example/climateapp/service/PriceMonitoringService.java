package com.example.climateapp.service;

import com.example.climateapp.entity.PriceAlerts;
import com.example.climateapp.entity.Product;
import com.example.climateapp.repository.PriceAlertsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceMonitoringService {

    @Autowired
    private PriceAlertsRepository priceAlertsRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private EmailService emailService;

    // Vérifier les alertes toutes les heures
    @Scheduled(fixedRate = 3600000) // 1 heure = 3600000 ms
    public void checkPriceAlerts() {
        System.out.println("🔍 Vérification des alertes prix...");
        
        List<PriceAlerts> activeAlerts = priceAlertsRepository.findByIsActive(true);
        System.out.println("Nombre d'alertes actives: " + activeAlerts.size());
        
        for (PriceAlerts alert : activeAlerts) {
            try {
                // Obtenir le meilleur prix actuel du produit
                Double currentBestPrice = productService.getBestPrice(alert.getProduct().getId());
                
                if (currentBestPrice != null && currentBestPrice <= alert.getTargetPrice()) {
                    // Le prix a atteint le seuil, envoyer l'alerte
                    Product product = alert.getProduct();
                    String productUrl = "http://localhost:4200/product/" + product.getId();
                    
                    emailService.sendPriceAlert(
                        alert.getEmail(),
                        product.getDescription(),
                        currentBestPrice,
                        alert.getTargetPrice(),
                        productUrl
                    );
                    
                    // Désactiver l'alerte pour éviter les spams
                    alert.setIsActive(false);
                    priceAlertsRepository.save(alert);
                    
                    System.out.println("✅ Alerte envoyée à " + alert.getEmail() + " pour le produit " + product.getDescription());
                }
                
            } catch (Exception e) {
                System.err.println("❌ Erreur lors de la vérification de l'alerte ID " + alert.getId() + ": " + e.getMessage());
            }
        }
    }

    // Méthode pour tester manuellement l'envoi d'alertes
    public void testAlert(String email, String productName) {
        emailService.sendPriceAlert(email, productName, 1000.0, 1200.0, "http://localhost:4200/product/1");
    }
}
