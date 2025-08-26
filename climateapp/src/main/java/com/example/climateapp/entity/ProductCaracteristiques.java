package com.example.climateapp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "product_caracteristiques")
@Getter
@Setter
public class ProductCaracteristiques {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "reference_produit", nullable = false, unique = true)
    private String referenceProduit;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "btu", nullable = false)
    private Integer btu;

    @Column(name = "inverter", nullable = false)
    private Boolean inverter = false;

    @Column(name = "cooling_mode", nullable = false)
    @Convert(converter = CoolingModeConverter.class)
    private CoolingMode coolingMode = CoolingMode.FROID;

    // One-to-one relationship with Product
    @OneToOne
    @JoinColumn(name = "reference_produit", referencedColumnName = "reference_produit", insertable = false, updatable = false)
    @JsonIgnoreProperties("caracteristiques")
    private Product product;

    public enum CoolingMode {
        FROID("Froid"),
        CHAUD_FROID("Chaud & Froid");
        
        private final String value;
        
        CoolingMode(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static CoolingMode fromValue(String value) {
            for (CoolingMode mode : CoolingMode.values()) {
                if (mode.getValue().equals(value)) {
                    return mode;
                }
            }
            throw new IllegalArgumentException("Unknown cooling mode: " + value);
        }
    }
    
    @Converter(autoApply = false)
    public static class CoolingModeConverter implements AttributeConverter<CoolingMode, String> {
        
        @Override
        public String convertToDatabaseColumn(CoolingMode coolingMode) {
            if (coolingMode == null) {
                return null;
            }
            return coolingMode.getValue();
        }
        
        @Override
        public CoolingMode convertToEntityAttribute(String value) {
            if (value == null) {
                return null;
            }
            return CoolingMode.fromValue(value);
        }
    }
}
