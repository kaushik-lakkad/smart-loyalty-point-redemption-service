package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.model.enums.TransactionType;
import com.ecommerce.loyalty.service.LoyaltyPointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Loyalty Points", description = "Smart Loyalty Point Redemption API")
@SecurityRequirement(name = "BearerAuth")
public class LoyaltyPointsController {
    
    private final LoyaltyPointsService loyaltyPointsService;
    
    @GetMapping("/users/{userId}/loyalty-points/balance")
    @Operation(summary = "Get user loyalty point balance",
               description = "Retrieves the current loyalty point balance for an authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved loyalty point balance",
                    content = @Content(schema = @Schema(implementation = LoyaltyPointBalanceResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoyaltyPointBalanceResponse> getLoyaltyPointBalance(
            @Parameter(description = "Unique identifier of the user", required = true)
            @PathVariable UUID userId) {
        return ResponseEntity.ok(loyaltyPointsService.getPointBalance(userId));
    }
    
    @GetMapping("/users/{userId}/loyalty-points/eligibility")
    @Operation(summary = "Check point redemption eligibility",
               description = "Validates whether a user is eligible to redeem loyalty points for a specific cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Eligibility check completed successfully",
                    content = @Content(schema = @Schema(implementation = RedemptionEligibilityResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RedemptionEligibilityResponse> checkRedemptionEligibility(
            @Parameter(description = "Unique identifier of the user", required = true)
            @PathVariable UUID userId,
            @Parameter(description = "Unique identifier of the shopping cart", required = true)
            @RequestParam String cartId,
            @Parameter(description = "Cart subtotal amount", required = true)
            @RequestParam BigDecimal cartSubtotal) {
        return ResponseEntity.ok(loyaltyPointsService.checkEligibility(userId, cartId, cartSubtotal));
    }
    
    @PostMapping("/users/{userId}/loyalty-points/conversion")
    @Operation(summary = "Calculate point-to-dollar conversion",
               description = "Calculates the dollar value for a specified number of loyalty points")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversion calculated successfully",
                    content = @Content(schema = @Schema(implementation = ConversionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid conversion request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ConversionResponse> calculatePointConversion(
            @Parameter(description = "Unique identifier of the user", required = true)
            @PathVariable UUID userId,
            @Valid @RequestBody ConversionRequest request) {
        return ResponseEntity.ok(loyaltyPointsService.calculateConversion(userId, request));
    }
    
    @PostMapping("/orders/{orderId}/redeem-points")
    @Operation(summary = "Redeem loyalty points for an order",
               description = "Applies loyalty points as a discount to an order during checkout")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Points redeemed successfully",
                    content = @Content(schema = @Schema(implementation = PointRedemptionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid redemption request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Order or user not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PointRedemptionResponse> redeemLoyaltyPoints(
            @Parameter(description = "Unique identifier of the order", required = true)
            @PathVariable UUID orderId,
            @Valid @RequestBody PointRedemptionRequest request) {
        return ResponseEntity.ok(loyaltyPointsService.redeemPoints(orderId, request));
    }
    
    @GetMapping("/users/{userId}/loyalty-points/transactions")
    @Operation(summary = "Get loyalty point transaction history",
               description = "Retrieves the transaction history for a user's loyalty points")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction history retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PointTransactionHistoryResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PointTransactionHistoryResponse> getPointTransactionHistory(
            @Parameter(description = "Unique identifier of the user", required = true)
            @PathVariable UUID userId,
            @Parameter(description = "Filter by transaction type")
            @RequestParam(required = false) TransactionType transactionType,
            @Parameter(description = "Filter transactions from this date")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Filter transactions until this date")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Page number for pagination")
            @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Number of transactions per page")
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return ResponseEntity.ok(loyaltyPointsService.getTransactionHistory(
                userId, transactionType, startDate, endDate, page, pageSize));
    }
    
    @PostMapping("/orders/{orderId}/refund-points")
    @Operation(summary = "Refund loyalty points for canceled order",
               description = "Refunds loyalty points to a user when an order is canceled")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Points refunded successfully",
                    content = @Content(schema = @Schema(implementation = PointRefundResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid refund request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Order or redemption not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PointRefundResponse> refundLoyaltyPoints(
            @Parameter(description = "Unique identifier of the canceled order", required = true)
            @PathVariable UUID orderId,
            @Valid @RequestBody PointRefundRequest request) {
        return ResponseEntity.ok(loyaltyPointsService.refundPoints(orderId, request));
    }
}