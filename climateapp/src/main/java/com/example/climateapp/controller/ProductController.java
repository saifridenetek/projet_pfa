package com.example.climateapp.controller;

import com.example.climateapp.dto.PriceHistoryDTO;
import com.example.climateapp.dto.ProductDTO;
import com.example.climateapp.entity.Product;
import com.example.climateapp.mapper.ProductMapper;
import com.example.climateapp.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductDTO> getAllProducts() {
        return productService.getAllProducts()
                .stream()
                .map(ProductMapper::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Integer id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ProductMapper.toDTO(product));
    }

    @GetMapping("/{id}/history")
    public List<PriceHistoryDTO> getPriceHistory(@PathVariable Integer id) {
        return productService.getPriceHistory(id);
    }

    @GetMapping("/cheapest")
    public List<ProductDTO> getCheapestProducts() {
        return productService.getCheapestProducts(5)
                .stream()
                .map(ProductMapper::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/filter")
    public List<ProductDTO> getFilteredProducts(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer btu,
            @RequestParam(required = false) String mode,
            @RequestParam(required = false) Boolean inverter,
            @RequestParam(required = false) String availability) {
        return productService.getFilteredProducts(brand, btu, mode, inverter, availability)
                .stream()
                .map(ProductMapper::toDTO)
                .collect(Collectors.toList());
    }
}
