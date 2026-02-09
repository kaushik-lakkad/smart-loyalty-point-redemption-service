package com.ecommerce.loyalty.dto;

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
public class RedemptionEligibilityResponse {
    private Boolean isEligible;
    private UUID userId;
    private String cartId;
    private Integer availablePoints;
    private BigDecimal cartSubtotal;
    private Integer minimumPointsRequired;
    private BigDecimal minimumCartAmount;
    private EligibilityChecks eligibilityChecks;
    private Integer maxRedeemablePoints;
    private BigDecimal maxRedeemableValue;
    private String ineligibilityReason;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EligibilityChecks {
        private Boolean hasMinimumPoints;
        private Boolean meetsCartMinimum;
        private Boolean isAuthenticated;
    }
}