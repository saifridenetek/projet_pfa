package com.example.climateapp.dto;

import lombok.Data;

@Data
public class ProductCaracteristiquesDTO {
    private Integer id;
    private String referenceProduit;
    private String brand;
    private Integer btu;
    private Boolean inverter;
    private String coolingMode;
}
