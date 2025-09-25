package com.example.climateapp.repository;

import com.example.climateapp.entity.Product;
import com.example.climateapp.entity.ProductCaracteristiques;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    @Query(value = "SELECT DISTINCT p.* FROM products p " +
            "INNER JOIN price_history ph ON p.id = ph.product_id " +
            "ORDER BY p.current_price ASC " +
            "LIMIT :limit", nativeQuery = true)
    List<Product> findCheapestProducts(@Param("limit") int limit);

    @Query("SELECT p FROM Product p JOIN p.caracteristiques c " +
            "WHERE (:brand IS NULL OR c.brand = :brand) " +
            "AND (:btu IS NULL OR c.btu = :btu) " +
            "AND (:mode IS NULL OR c.coolingMode = :mode) " +
            "AND (:inverter IS NULL OR c.inverter = :inverter) " +
            "AND (:availability IS NULL OR p.disponibilite = :availability)")
    List<Product> findWithFilters(@Param("brand") String brand,
                                  @Param("btu") Integer btu,
                                  @Param("mode") ProductCaracteristiques.CoolingMode mode,
                                  @Param("inverter") Boolean inverter,
                                  @Param("availability") Product.Disponibilite availability);

    @Query("SELECT p FROM Product p JOIN p.caracteristiques c " +
            "WHERE c.brand = :brand AND c.btu = :btu")
    List<Product> findSimilarProducts(@Param("brand") String brand, 
                                     @Param("btu") Integer btu);

    List<Product> findBySource(String source);
}
