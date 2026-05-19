package com.inventory.bth01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockRequest {
    @NotBlank(message = "SKU cannot be blank")
    private String sku;

    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;
}
