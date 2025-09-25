package com.example.climateapp.mapper;

import com.example.climateapp.dto.ProductCaracteristiquesDTO;
import com.example.climateapp.dto.ProductDTO;
import com.example.climateapp.entity.Product;
import com.example.climateapp.entity.ProductCaracteristiques;

public class ProductMapper {

    public static ProductDTO toDTO(Product product) {
        return toDTO(product, null);
    }
    
    public static ProductDTO toDTO(Product product, Double realCurrentPrice) {
        if (product == null) {
            return null;
        }
        
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId(product.getId());
        productDTO.setSource(product.getSource());
        productDTO.setProductId(product.getProductId());
        productDTO.setReferenceProduit(product.getReferenceProduit());
        productDTO.setUrl(product.getUrl());
        productDTO.setDescription(product.getDescription());
        productDTO.setDisponibilite(product.getDisponibilite().getValue());
        productDTO.setWarrantyYears(product.getWarrantyYears());
        productDTO.setColor(product.getColor());
        productDTO.setMainImageUrl(product.getMainImageUrl());
        productDTO.setScrapingDate(product.getScrapingDate());
        productDTO.setCreatedAt(product.getCreatedAt());
        productDTO.setCurrentPrice(realCurrentPrice != null ? realCurrentPrice : product.getCurrentPrice());
        
        if (product.getCaracteristiques() != null) {
            productDTO.setCaracteristiques(toCaracteristiquesDTO(product.getCaracteristiques()));
        }
        
        return productDTO;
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
}
