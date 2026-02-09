package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResponse {
    private Integer pointsToRedeem;
    private BigDecimal dollarValue;
    private Integer conversionRate;
    private BigDecimal remainingBalance;
    private Boolean isPartialPaymentRequired;
    private Integer maxRedemptionLimit;
    private BigDecimal maxRedemptionValue;
}