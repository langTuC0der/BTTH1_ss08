package com.inventory.bth01.controller;

import com.inventory.bth01.dto.StockRequest;
import com.inventory.bth01.service.ProductService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@AllArgsConstructor
public class ProductController {
    private final ProductService productService;
    
    @PostMapping("/stock-in")
    public ResponseEntity<?> stockIn(@Valid @RequestBody StockRequest request) {
        try {
            productService.stockIn(request.getSku(), request.getQuantity());
            return ResponseEntity.ok("Stock in successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/stock-out")
    public ResponseEntity<?> stockOut(@Valid @RequestBody StockRequest request) {
        try {
            productService.stockOut(request.getSku(), request.getQuantity());
            return ResponseEntity.ok("Stock out successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/inspect")
    public ResponseEntity<Map<String, Object>> inspect() {
        Map<String, Object> result = productService.inspectInventory();
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok("Product deleted");
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
