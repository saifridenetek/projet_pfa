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
import java.util.Map;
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
                .map(product -> {
                    Double bestPrice = productService.getBestPrice(product.getId());
                    return ProductMapper.toDTO(product, bestPrice);
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Integer id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        Double bestPrice = productService.getBestPrice(product.getId());
        return ResponseEntity.ok(ProductMapper.toDTO(product, bestPrice));
    }

    @GetMapping("/{id}/history")
    public List<PriceHistoryDTO> getPriceHistory(@PathVariable Integer id) {
        return productService.getPriceHistory(id);
    }

    @GetMapping("/{id}/prices-by-source")
    public Map<String, Double> getPricesBySource(@PathVariable Integer id) {
        return productService.getCurrentPricesBySource(id);
    }

    @GetMapping("/{id}/best-price")
    public Double getBestPrice(@PathVariable Integer id) {
        return productService.getBestPrice(id);
    }

    @GetMapping("/{id}/best-price-product")
    public ResponseEntity<ProductDTO> getBestPriceProduct(@PathVariable Integer id) {
        Product bestPriceProduct = productService.getBestPriceProduct(id);
        if (bestPriceProduct == null) {
            return ResponseEntity.notFound().build();
        }
        Double bestPrice = productService.getBestPrice(id);
        return ResponseEntity.ok(ProductMapper.toDTO(bestPriceProduct, bestPrice));
    }

    @GetMapping("/cheapest")
    public List<ProductDTO> getCheapestProducts() {
        return productService.getCheapestProducts(5)
                .stream()
                .map(product -> {
                    Double bestPrice = productService.getBestPrice(product.getId());
                    return ProductMapper.toDTO(product, bestPrice);
                })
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
                .map(product -> {
                    Double bestPrice = productService.getBestPrice(product.getId());
                    return ProductMapper.toDTO(product, bestPrice);
                })
                .collect(Collectors.toList());
    }
}
