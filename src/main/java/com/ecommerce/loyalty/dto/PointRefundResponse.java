package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointRefundResponse {
    private UUID orderId;
    private UUID userId;
    private UUID refundId;
    private UUID redemptionId;
    private Integer pointsRefunded;
    private Integer newPointBalance;
    private LocalDateTime refundTimestamp;
    private LocalDateTime estimatedAvailability;
    private String transactionId;
    private Boolean notificationSent;
}