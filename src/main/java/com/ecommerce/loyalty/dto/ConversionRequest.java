package com.ecommerce.loyalty.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionRequest {
    
    @NotNull(message = "Points to redeem is required")
    @Min(value = 1, message = "Points must be at least 1")
    @Max(value = 5000, message = "Cannot redeem more than 5000 points per transaction")
    private Integer pointsToRedeem;
    
    @NotNull(message = "Cart subtotal is required")
    @Min(value = 0, message = "Cart subtotal must be positive")
    private BigDecimal cartSubtotal;
}