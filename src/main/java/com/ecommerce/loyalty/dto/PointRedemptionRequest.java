package com.ecommerce.loyalty.dto;

import com.ecommerce.loyalty.model.enums.PaymentMethodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointRedemptionRequest {
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotNull(message = "Points to redeem is required")
    @Min(value = 500, message = "Minimum 500 points required for redemption")
    @Max(value = 5000, message = "Maximum 5000 points can be redeemed per transaction")
    private Integer pointsToRedeem;
    
    @NotNull(message = "Cart subtotal is required")
    @Min(value = 20, message = "Cart minimum of $20.00 required to redeem points")
    private BigDecimal cartSubtotal;
    
    @NotNull(message = "Shipping fee is required")
    @Min(value = 0, message = "Shipping fee must be positive")
    private BigDecimal shippingFee;
    
    @NotNull(message = "Tax amount is required")
    @Min(value = 0, message = "Tax amount must be positive")
    private BigDecimal taxAmount;
    
    private SecondaryPaymentMethod secondaryPaymentMethod;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SecondaryPaymentMethod {
        @NotNull(message = "Payment method type is required")
        private PaymentMethodType type;
        private String cardToken;
        private String paypalToken;
    }
}