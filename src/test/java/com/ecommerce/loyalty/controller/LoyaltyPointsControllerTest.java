package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.model.enums.PaymentMethodType;
import com.ecommerce.loyalty.service.LoyaltyPointsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoyaltyPointsController.class)
class LoyaltyPointsControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private LoyaltyPointsService loyaltyPointsService;
    
    @Test
    @DisplayName("GET /users/{userId}/loyalty-points/balance - Should return point balance")
    void testGetLoyaltyPointBalance() throws Exception {
        // Arrange
        UUID userId = UUID.randomUUID();
        LoyaltyPointBalanceResponse response = LoyaltyPointBalanceResponse.builder()
                .userId(userId)
                .totalPoints(2500)
                .availablePoints(2500)
                .expiringPoints(Collections.emptyList())
                .isEligibleForRedemption(true)
                .minimumRedemptionThreshold(500)
                .lastUpdated(LocalDateTime.now())
                .build();
        
        when(loyaltyPointsService.getPointBalance(userId)).thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(get("/v1/users/{userId}/loyalty-points/balance", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.totalPoints").value(2500))
                .andExpect(jsonPath("$.availablePoints").value(2500))
                .andExpect(jsonPath("$.isEligibleForRedemption").value(true));
    }
    
    @Test
    @DisplayName("GET /users/{userId}/loyalty-points/eligibility - Should check eligibility")
    void testCheckRedemptionEligibility() throws Exception {
        // Arrange
        UUID userId = UUID.randomUUID();
        String cartId = "cart-12345";
        BigDecimal cartSubtotal = new BigDecimal("45.99");
        
        RedemptionEligibilityResponse response = RedemptionEligibilityResponse.builder()
                .isEligible(true)
                .userId(userId)
                .cartId(cartId)
                .availablePoints(2500)
                .cartSubtotal(cartSubtotal)
                .minimumPointsRequired(500)
                .minimumCartAmount(new BigDecimal("20.00"))
                .eligibilityChecks(RedemptionEligibilityResponse.EligibilityChecks.builder()
                        .hasMinimumPoints(true)
                        .meetsCartMinimum(true)
                        .isAuthenticated(true)
                        .build())
                .maxRedeemablePoints(2500)
                .maxRedeemableValue(new BigDecimal("25.00"))
                .build();
        
        when(loyaltyPointsService.checkEligibility(eq(userId), eq(cartId), any(BigDecimal.class)))
                .thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(get("/v1/users/{userId}/loyalty-points/eligibility", userId)
                        .param("cartId", cartId)
                        .param("cartSubtotal", "45.99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isEligible").value(true))
                .andExpect(jsonPath("$.eligibilityChecks.hasMinimumPoints").value(true))
                .andExpect(jsonPath("$.eligibilityChecks.meetsCartMinimum").value(true));
    }
    
    @Test
    @DisplayName("POST /users/{userId}/loyalty-points/conversion - Should calculate conversion")
    void testCalculatePointConversion() throws Exception {
        // Arrange
        UUID userId = UUID.randomUUID();
        ConversionRequest request = ConversionRequest.builder()
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("75.00"))
                .build();
        
        ConversionResponse response = ConversionResponse.builder()
                .pointsToRedeem(2000)
                .dollarValue(new BigDecimal("20.00"))
                .conversionRate(100)
                .remainingBalance(new BigDecimal("55.00"))
                .isPartialPaymentRequired(true)
                .maxRedemptionLimit(5000)
                .maxRedemptionValue(new BigDecimal("50.00"))
                .build();
        
        when(loyaltyPointsService.calculateConversion(eq(userId), any(ConversionRequest.class)))
                .thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(post("/v1/users/{userId}/loyalty-points/conversion", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsToRedeem").value(2000))
                .andExpect(jsonPath("$.dollarValue").value(20.00))
                .andExpect(jsonPath("$.conversionRate").value(100))
                .andExpect(jsonPath("$.isPartialPaymentRequired").value(true));
    }
    
    @Test
    @DisplayName("POST /orders/{orderId}/redeem-points - Should redeem points successfully")
    void testRedeemLoyaltyPoints() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(userId)
                .pointsToRedeem(3000)
                .cartSubtotal(new BigDecimal("75.00"))
                .shippingFee(new BigDecimal("10.00"))
                .taxAmount(new BigDecimal("6.80"))
                .secondaryPaymentMethod(PointRedemptionRequest.SecondaryPaymentMethod.builder()
                        .type(PaymentMethodType.CREDIT_CARD)
                        .cardToken("tok_visa_4242")
                        .build())
                .build();
        
        PointRedemptionResponse response = PointRedemptionResponse.builder()
                .orderId(orderId)
                .userId(userId)
                .redemptionId(UUID.randomUUID())
                .pointsRedeemed(3000)
                .discountApplied(new BigDecimal("30.00"))
                .orderSummary(PointRedemptionResponse.OrderSummary.builder()
                        .productSubtotal(new BigDecimal("75.00"))
                        .pointDiscount(new BigDecimal("-30.00"))
                        .subtotalAfterDiscount(new BigDecimal("45.00"))
                        .shippingFee(new BigDecimal("10.00"))
                        .taxAmount(new BigDecimal("6.80"))
                        .totalAmount(new BigDecimal("61.80"))
                        .build())
                .paymentBreakdown(PointRedemptionResponse.PaymentBreakdown.builder()
                        .pointsUsed(new BigDecimal("30.00"))
                        .secondaryPayment(new BigDecimal("31.80"))
                        .secondaryPaymentMethod("CREDIT_CARD")
                        .build())
                .newPointBalance(500)
                .transactionId("txn-xyz789")
                .timestamp(LocalDateTime.now())
                .willEarnPointsOnOrder(false)
                .build();
        
        when(loyaltyPointsService.redeemPoints(eq(orderId), any(PointRedemptionRequest.class)))
                .thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(post("/v1/orders/{orderId}/redeem-points", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsRedeemed").value(3000))
                .andExpect(jsonPath("$.discountApplied").value(30.00))
                .andExpect(jsonPath("$.willEarnPointsOnOrder").value(false))
                .andExpect(jsonPath("$.orderSummary.totalAmount").value(61.80));
    }
    
    @Test
    @DisplayName("POST /orders/{orderId}/refund-points - Should refund points successfully")
    void testRefundLoyaltyPoints() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID redemptionId = UUID.randomUUID();
        
        PointRefundRequest request = PointRefundRequest.builder()
                .userId(userId)
                .redemptionId(redemptionId)
                .cancellationReason("Customer requested cancellation")
                .build();
        
        PointRefundResponse response = PointRefundResponse.builder()
                .orderId(orderId)
                .userId(userId)
                .refundId(UUID.randomUUID())
                .redemptionId(redemptionId)
                .pointsRefunded(3000)
                .newPointBalance(3500)
                .refundTimestamp(LocalDateTime.now())
                .estimatedAvailability(LocalDateTime.now())
                .transactionId("txn-refund-001")
                .notificationSent(true)
                .build();
        
        when(loyaltyPointsService.refundPoints(eq(orderId), any(PointRefundRequest.class)))
                .thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(post("/v1/orders/{orderId}/refund-points", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsRefunded").value(3000))
                .andExpect(jsonPath("$.newPointBalance").value(3500))
                .andExpect(jsonPath("$.notificationSent").value(true));
    }
    
    @Test
    @DisplayName("POST /orders/{orderId}/redeem-points - Should return 400 for invalid request")
    void testRedeemPointsWithInvalidRequest() throws Exception {
        // Arrange
        UUID orderId = UUID.randomUUID();
        
        PointRedemptionRequest invalidRequest = PointRedemptionRequest.builder()
                .userId(null) // Invalid - null userId
                .pointsToRedeem(100) // Invalid - below minimum 500
                .cartSubtotal(new BigDecimal("10.00")) // Invalid - below $20 minimum
                .shippingFee(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("1.00"))
                .build();
        
        // Act & Assert
        mockMvc.perform(post("/v1/orders/{orderId}/redeem-points", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}