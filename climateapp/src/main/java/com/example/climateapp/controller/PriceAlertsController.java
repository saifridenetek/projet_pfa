package com.example.climateapp.controller;

import com.example.climateapp.dto.PriceAlertDTO;
import com.example.climateapp.entity.PriceAlerts;
import com.example.climateapp.entity.Product;
import com.example.climateapp.repository.PriceAlertsRepository;
import com.example.climateapp.repository.ProductRepository;
import com.example.climateapp.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class PriceAlertsController {
    
    private final PriceAlertsRepository priceAlertsRepository;
    private final ProductRepository productRepository;
    private final EmailService emailService;

    @Autowired
    public PriceAlertsController(PriceAlertsRepository priceAlertsRepository, ProductRepository productRepository, EmailService emailService) {
        this.priceAlertsRepository = priceAlertsRepository;
        this.productRepository = productRepository;
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<?> createAlert(@RequestBody PriceAlerts alert) {
        try {
            System.out.println("Tentative de création d'alerte pour le produit ID: " + alert.getProduct().getId());
            System.out.println("Email: " + alert.getEmail());
            System.out.println("Prix cible: " + alert.getTargetPrice());
            
            // Récupérer le produit existant depuis la base de données
            Product product = productRepository.findById(alert.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID: " + alert.getProduct().getId()));
            
            System.out.println("Produit trouvé: " + product.getDescription());
            
            // Associer le produit complet à l'alerte
            alert.setProduct(product);
            alert.setCreatedAt(LocalDateTime.now());
            alert.setIsActive(true);
            
            PriceAlerts savedAlert = priceAlertsRepository.save(alert);
            System.out.println("Alerte créée avec succès, ID: " + savedAlert.getId());
            
            // Envoyer un email de confirmation
            try {
                emailService.sendAlertConfirmation(
                    savedAlert.getEmail(),
                    savedAlert.getProduct().getDescription(),
                    savedAlert.getTargetPrice()
                );
                System.out.println("Email de confirmation envoyé à: " + savedAlert.getEmail());
            } catch (Exception emailError) {
                System.err.println("Erreur lors de l'envoi de l'email de confirmation: " + emailError.getMessage());
                // Ne pas faire échouer la création de l'alerte si l'email échoue
            }
            
            // Retourner un DTO au lieu de l'entité complète pour éviter la récursion
            PriceAlertDTO responseDTO = PriceAlertDTO.fromEntity(savedAlert);
            return ResponseEntity.ok(responseDTO);
            
        } catch (Exception e) {
            System.err.println("Erreur lors de la création de l'alerte: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @GetMapping
    public List<PriceAlerts> getAlertsByEmail(@RequestParam String email) {
        return priceAlertsRepository.findByEmailAndIsActive(email, true);
    }

    @GetMapping("/test-email")
    public ResponseEntity<String> testEmail(@RequestParam String email) {
        try {
            emailService.sendAlertConfirmation(email, "Test Climatiseur 12000 BTU", 1200.0);
            return ResponseEntity.ok("Email de test envoyé avec succès à " + email);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur lors de l'envoi de l'email: " + e.getMessage());
        }
    }
}
