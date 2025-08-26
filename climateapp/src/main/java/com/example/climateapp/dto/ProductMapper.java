package com.example.climateapp.dto;

import com.example.climateapp.entity.Product;
import com.example.climateapp.entity.ProductCaracteristiques;
import java.util.List;
import java.util.stream.Collectors;

/**
 * This class helps convert entities to DTOs to avoid circular references
 */
public class ProductMapper {
    
    public static ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setSource(product.getSource());
        dto.setProductId(product.getProductId());
        dto.setReferenceProduit(product.getReferenceProduit());
        dto.setUrl(product.getUrl());
        dto.setDescription(product.getDescription());
        dto.setDisponibilite(product.getDisponibilite().toString());
        dto.setWarrantyYears(product.getWarrantyYears());
        dto.setColor(product.getColor());
        dto.setMainImageUrl(product.getMainImageUrl());
        dto.setScrapingDate(product.getScrapingDate());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setCurrentPrice(product.getCurrentPrice());
        
        if (product.getCaracteristiques() != null) {
            dto.setCaracteristiques(toCaracteristiquesDTO(product.getCaracteristiques()));
        }
        
        return dto;
    }
    
    public static ProductCaracteristiquesDTO toCaracteristiquesDTO(ProductCaracteristiques caracteristiques) {
        if (caracteristiques == null) {
            return null;
        }
        
        ProductCaracteristiquesDTO dto = new ProductCaracteristiquesDTO();
        dto.setId(caracteristiques.getId());
        dto.setReferenceProduit(caracteristiques.getReferenceProduit());
        dto.setBrand(caracteristiques.getBrand());
        dto.setBtu(caracteristiques.getBtu());
        dto.setInverter(caracteristiques.getInverter());
        dto.setCoolingMode(caracteristiques.getCoolingMode().toString());
        
        return dto;
    }
    
    public static List<ProductDTO> toDTOList(List<Product> products) {
        return products.stream()
            .map(ProductMapper::toDTO)
            .collect(Collectors.toList());
    }
}
