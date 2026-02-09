package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointRedemptionResponse {
    private UUID orderId;
    private UUID userId;
    private UUID redemptionId;
    private Integer pointsRedeemed;
    private BigDecimal discountApplied;
    private OrderSummary orderSummary;
    private PaymentBreakdown paymentBreakdown;
    private Integer newPointBalance;
    private String transactionId;
    private LocalDateTime timestamp;
    private Boolean willEarnPointsOnOrder;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderSummary {
        private BigDecimal productSubtotal;
        private BigDecimal pointDiscount;
        private BigDecimal subtotalAfterDiscount;
        private BigDecimal shippingFee;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentBreakdown {
        private BigDecimal pointsUsed;
        private BigDecimal secondaryPayment;
        private String secondaryPaymentMethod;
    }
}