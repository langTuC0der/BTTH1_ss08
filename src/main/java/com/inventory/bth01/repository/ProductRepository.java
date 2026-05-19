package com.inventory.bth01.repository;

import com.inventory.bth01.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity + :quantity WHERE p.sku = :sku")
    int updateQuantityBySku(String sku, Integer quantity);

    @Query("SELECT COALESCE(SUM(p.quantity * p.price), 0) FROM Product p")
    Double getTotalInventoryValue();
}
