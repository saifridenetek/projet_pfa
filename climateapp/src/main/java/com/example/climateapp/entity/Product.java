package com.example.climateapp.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "source", nullable = false)
    private String source;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "reference_produit", nullable = false)
    private String referenceProduit;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "disponibilite", nullable = false)
    @Convert(converter = DisponibiliteConverter.class)
    private Disponibilite disponibilite;

    @Column(name = "warranty_years")
    private Integer warrantyYears;

    @Column(name = "color")
    private String color;

    @Column(name = "main_image_url", nullable = false)
    private String mainImageUrl;

    @Column(name = "scraping_date", nullable = false)
    private LocalDateTime scrapingDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Relationships
    @OneToOne(cascade = CascadeType.ALL, mappedBy = "product")
    @JsonIgnoreProperties("product")
    private ProductCaracteristiques caracteristiques;

    // Helper method to get current price (mock data)
    @Transient
    public Double getCurrentPrice() {
        // Mock prices based on BTU for demo
        if (caracteristiques != null) {
            int btu = caracteristiques.getBtu();
            if (btu <= 9000) return 850.0;
            if (btu <= 12000) return 1200.0;
            if (btu <= 18000) return 1650.0;
            return 2200.0;
        }
        return 1000.0;
    }

    // Make Disponibilite public so it can be used in service
    public enum Disponibilite {
        @JsonValue
        EN_STOCK("En Stock"),
        SUR_COMMANDE("Sur Commande"),
        EPUISE("Epuisé");

        private final String value;

        Disponibilite(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @JsonCreator
        public static Disponibilite fromValue(String value) {
            for (Disponibilite disponibilite : Disponibilite.values()) {
                if (disponibilite.value.equals(value)) {
                    return disponibilite;
                }
            }
            throw new IllegalArgumentException("Unknown value: " + value);
        }
    }

    @Converter(autoApply = false)
    public static class DisponibiliteConverter implements AttributeConverter<Disponibilite, String> {
        
        @Override
        public String convertToDatabaseColumn(Disponibilite disponibilite) {
            if (disponibilite == null) {
                return null;
            }
            return disponibilite.getValue();
        }
        
        @Override
        public Disponibilite convertToEntityAttribute(String value) {
            if (value == null) {
                return null;
            }
            return Disponibilite.fromValue(value);
        }
    }
}
