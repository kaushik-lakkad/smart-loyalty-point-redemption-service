package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyPointBalanceResponse {
    private UUID userId;
    private Integer totalPoints;
    private Integer availablePoints;
    private List<ExpiringPointInfo> expiringPoints;
    private Boolean isEligibleForRedemption;
    private Integer minimumRedemptionThreshold;
    private LocalDateTime lastUpdated;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpiringPointInfo {
        private Integer points;
        private LocalDateTime expirationDate;
    }
}