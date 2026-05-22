package com.inventory.bth01.service;

import com.inventory.bth01.model.Product;
import com.inventory.bth01.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional
    public void stockIn(String sku, Integer quantity) {
        productRepository.findBySku(sku).ifPresentOrElse(
                existingProduct -> {
                    existingProduct.setQuantity(existingProduct.getQuantity() + quantity);
                    productRepository.save(existingProduct);
                },
                () -> {
                    Product newProduct = new Product();
                    newProduct.setSku(sku);
                    newProduct.setQuantity(quantity);
                    newProduct.setName("Sản phẩm mới " + sku);
                    newProduct.setPrice(0.0);
                    productRepository.save(newProduct);
                }
        );
    }

    @Transactional
    public void stockOut(String sku, Integer quantity) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Product not found with SKU: " + sku));

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for SKU: " + sku);
        }

        product.setQuantity(product.getQuantity() - quantity);
        productRepository.save(product);
    }

    public Map<String, Object> inspectInventory() {
        long totalQuantity = productRepository.findAll().stream()
                .mapToLong(Product::getQuantity)
                .sum();

        Double totalValue = productRepository.getTotalInventoryValue();

        if (totalValue == null) {
            totalValue = 0.0;
        }

        return Map.of(
                "totalQuantity", totalQuantity,
                "totalValue", totalValue
        );
    }

    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}