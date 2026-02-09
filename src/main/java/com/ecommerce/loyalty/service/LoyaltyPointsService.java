package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.exception.LoyaltyPointsException;
import com.ecommerce.loyalty.model.Order;
import com.ecommerce.loyalty.model.PointTransaction;
import com.ecommerce.loyalty.model.User;
import com.ecommerce.loyalty.model.enums.OrderStatus;
import com.ecommerce.loyalty.model.enums.TransactionType;
import com.ecommerce.loyalty.repository.OrderRepository;
import com.ecommerce.loyalty.repository.PointTransactionRepository;
import com.ecommerce.loyalty.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoyaltyPointsService {
    
    private static final Integer MINIMUM_POINTS_FOR_REDEMPTION = 500;
    private static final Integer MAX_POINTS_PER_TRANSACTION = 5000;
    private static final BigDecimal MINIMUM_CART_AMOUNT = new BigDecimal("20.00");
    private static final Integer CONVERSION_RATE = 100; // 100 points = $1.00
    private static final BigDecimal MAX_REDEMPTION_VALUE = new BigDecimal("50.00");
    private static final Integer POINT_EXPIRATION_MONTHS = 12;
    
    private final UserRepository userRepository;
    private final PointTransactionRepository transactionRepository;
    private final OrderRepository orderRepository;
    
    @Transactional(readOnly = true)
    public LoyaltyPointBalanceResponse getPointBalance(UUID userId) {
        User user = findUserById(userId);
        
        List<PointTransaction> expiringPoints = transactionRepository
                .findExpiringPointsByUser(user, LocalDateTime.now());
        
        List<LoyaltyPointBalanceResponse.ExpiringPointInfo> expiringPointInfos = expiringPoints.stream()
                .map(pt -> LoyaltyPointBalanceResponse.ExpiringPointInfo.builder()
                        .points(pt.getPoints())
                        .expirationDate(pt.getExpirationDate())
                        .build())
                .collect(Collectors.toList());
        
        return LoyaltyPointBalanceResponse.builder()
                .userId(user.getId())
                .totalPoints(user.getTotalPoints())
                .availablePoints(user.getAvailablePoints())
                .expiringPoints(expiringPointInfos)
                .isEligibleForRedemption(user.getAvailablePoints() >= MINIMUM_POINTS_FOR_REDEMPTION)
                .minimumRedemptionThreshold(MINIMUM_POINTS_FOR_REDEMPTION)
                .lastUpdated(user.getUpdatedAt())
                .build();
    }
    
    @Transactional(readOnly = true)
    public RedemptionEligibilityResponse checkEligibility(
            UUID userId, String cartId, BigDecimal cartSubtotal) {
        
        User user = findUserById(userId);
        
        boolean hasMinimumPoints = user.getAvailablePoints() >= MINIMUM_POINTS_FOR_REDEMPTION;
        boolean meetsCartMinimum = cartSubtotal.compareTo(MINIMUM_CART_AMOUNT) >= 0;
        boolean isAuthenticated = true; // User is authenticated if we found them
        
        boolean isEligible = hasMinimumPoints && meetsCartMinimum && isAuthenticated;
        
        Integer maxRedeemablePoints = Math.min(user.getAvailablePoints(), MAX_POINTS_PER_TRANSACTION);
        BigDecimal maxRedeemableValue = convertPointsToDollars(maxRedeemablePoints);
        
        String ineligibilityReason = null;
        if (!isEligible) {
            if (!hasMinimumPoints) {
                ineligibilityReason = "You need at least " + MINIMUM_POINTS_FOR_REDEMPTION + " points to redeem";
            } else if (!meetsCartMinimum) {
                ineligibilityReason = "Cart subtotal must be at least $" + MINIMUM_CART_AMOUNT + " to redeem points";
            }
        }
        
        return RedemptionEligibilityResponse.builder()
                .isEligible(isEligible)
                .userId(userId)
                .cartId(cartId)
                .availablePoints(user.getAvailablePoints())
                .cartSubtotal(cartSubtotal)
                .minimumPointsRequired(MINIMUM_POINTS_FOR_REDEMPTION)
                .minimumCartAmount(MINIMUM_CART_AMOUNT)
                .eligibilityChecks(RedemptionEligibilityResponse.EligibilityChecks.builder()
                        .hasMinimumPoints(hasMinimumPoints)
                        .meetsCartMinimum(meetsCartMinimum)
                        .isAuthenticated(isAuthenticated)
                        .build())
                .maxRedeemablePoints(maxRedeemablePoints)
                .maxRedeemableValue(maxRedeemableValue)
                .ineligibilityReason(ineligibilityReason)
                .build();
    }
    
    @Transactional(readOnly = true)
    public ConversionResponse calculateConversion(UUID userId, ConversionRequest request) {
        User user = findUserById(userId);
        
        if (request.getPointsToRedeem() > MAX_POINTS_PER_TRANSACTION) {
            throw new LoyaltyPointsException(
                    "EXCEEDS_MAX_REDEMPTION",
                    "Cannot redeem more than " + MAX_POINTS_PER_TRANSACTION + " points ($" + MAX_REDEMPTION_VALUE + ") per transaction",
                    Map.of(
                            "requestedPoints", request.getPointsToRedeem(),
                            "maxAllowedPoints", MAX_POINTS_PER_TRANSACTION,
                            "maxAllowedValue", MAX_REDEMPTION_VALUE
                    )
            );
        }
        
        BigDecimal dollarValue = convertPointsToDollars(request.getPointsToRedeem());
        BigDecimal remainingBalance = request.getCartSubtotal().subtract(dollarValue);
        boolean isPartialPaymentRequired = remainingBalance.compareTo(BigDecimal.ZERO) > 0;
        
        return ConversionResponse.builder()
                .pointsToRedeem(request.getPointsToRedeem())
                .dollarValue(dollarValue)
                .conversionRate(CONVERSION_RATE)
                .remainingBalance(remainingBalance.max(BigDecimal.ZERO))
                .isPartialPaymentRequired(isPartialPaymentRequired)
                .maxRedemptionLimit(MAX_POINTS_PER_TRANSACTION)
                .maxRedemptionValue(MAX_REDEMPTION_VALUE)
                .build();
    }
    
    @Transactional
    public PointRedemptionResponse redeemPoints(UUID orderId, PointRedemptionRequest request) {
        User user = findUserById(request.getUserId());
        
        // Validate eligibility
        validateRedemption(user, request);
        
        // Calculate discount and order totals
        BigDecimal discountApplied = convertPointsToDollars(request.getPointsToRedeem());
        BigDecimal subtotalAfterDiscount = request.getCartSubtotal().subtract(discountApplied);
        BigDecimal totalAmount = subtotalAfterDiscount
                .add(request.getShippingFee())
                .add(request.getTaxAmount());
        
        // Deduct points from user
        user.deductPoints(request.getPointsToRedeem());
        userRepository.save(user);
        
        // Create redemption transaction
        UUID redemptionId = UUID.randomUUID();
        PointTransaction transaction = PointTransaction.builder()
                .user(user)
                .type(TransactionType.REDEEMED)
                .points(-request.getPointsToRedeem())
                .dollarValue(discountApplied.negate())
                .description("Points redeemed for order #" + orderId)
                .orderId(orderId)
                .redemptionId(redemptionId)
                .build();
        transactionRepository.save(transaction);
        
        // Create order
        String secondaryPaymentMethod = request.getSecondaryPaymentMethod() != null ?
                request.getSecondaryPaymentMethod().getType().name() : null;
        
        Order order = Order.builder()
                .id(orderId)
                .user(user)
                .productSubtotal(request.getCartSubtotal())
                .pointDiscount(discountApplied.negate())
                .shippingFee(request.getShippingFee())
                .taxAmount(request.getTaxAmount())
                .totalAmount(totalAmount)
                .pointsRedeemed(request.getPointsToRedeem())
                .redemptionId(redemptionId)
                .status(OrderStatus.CONFIRMED)
                .willEarnPoints(false) // BR-03: No points earned when points are redeemed
                .secondaryPaymentMethod(secondaryPaymentMethod)
                .secondaryPaymentAmount(totalAmount)
                .paymentTransactionId("txn-" + UUID.randomUUID())
                .build();
        orderRepository.save(order);
        
        log.info("Points redeemed successfully. User: {}, Points: {}, Order: {}",
                user.getId(), request.getPointsToRedeem(), orderId);
        
        return buildRedemptionResponse(order, user, redemptionId, discountApplied);
    }
    
    @Transactional(readOnly = true)
    public PointTransactionHistoryResponse getTransactionHistory(
            UUID userId, TransactionType type, LocalDateTime startDate,
            LocalDateTime endDate, Integer page, Integer pageSize) {
        
        User user = findUserById(userId);
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        
        Page<PointTransaction> transactionPage;
        
        if (type != null && startDate != null && endDate != null) {
            transactionPage = transactionRepository.findByUserAndTypeAndDateRange(
                    user, type, startDate, endDate, pageable);
        } else if (type != null) {
            transactionPage = transactionRepository.findByUserAndTypeOrderByTimestampDesc(
                    user, type, pageable);
        } else if (startDate != null && endDate != null) {
            transactionPage = transactionRepository.findByUserAndDateRange(
                    user, startDate, endDate, pageable);
        } else {
            transactionPage = transactionRepository.findByUserOrderByTimestampDesc(
                    user, pageable);
        }
        
        List<PointTransactionHistoryResponse.PointTransactionDto> transactions = transactionPage.getContent()
                .stream()
                .map(this::mapToTransactionDto)
                .collect(Collectors.toList());
        
        return PointTransactionHistoryResponse.builder()
                .userId(userId)
                .transactions(transactions)
                .pagination(PointTransactionHistoryResponse.PaginationInfo.builder()
                        .currentPage(page)
                        .pageSize(pageSize)
                        .totalTransactions(transactionPage.getTotalElements())
                        .totalPages(transactionPage.getTotalPages())
                        .build())
                .build();
    }
    
    @Transactional
    public PointRefundResponse refundPoints(UUID orderId, PointRefundRequest request) {
        User user = findUserById(request.getUserId());
        
        // Find the redemption transaction
        PointTransaction redemptionTransaction = transactionRepository
                .findByRedemptionId(request.getRedemptionId())
                .orElseThrow(() -> new LoyaltyPointsException(
                        "REDEMPTION_NOT_FOUND",
                        "No point redemption found for this order",
                        Map.of("orderId", orderId)
                ));
        
        // Check if already refunded
        if (redemptionTransaction.getRefundId() != null) {
            throw new LoyaltyPointsException(
                    "ALREADY_REFUNDED",
                    "Points have already been refunded for this order",
                    Map.of(
                            "orderId", orderId,
                            "previousRefundId", redemptionTransaction.getRefundId()
                    )
            );
        }
        
        Integer pointsToRefund = Math.abs(redemptionTransaction.getPoints());
        
        // Refund points to user
        user.addPoints(pointsToRefund);
        userRepository.save(user);
        
        // Create refund transaction
        UUID refundId = UUID.randomUUID();
        PointTransaction refundTransaction = PointTransaction.builder()
                .user(user)
                .type(TransactionType.REFUNDED)
                .points(pointsToRefund)
                .dollarValue(redemptionTransaction.getDollarValue().negate())
                .description("Points refunded for canceled order #" + orderId)
                .orderId(orderId)
                .redemptionId(request.getRedemptionId())
                .refundId(refundId)
                .build();
        transactionRepository.save(refundTransaction);
        
        // Update redemption transaction with refund ID
        redemptionTransaction.setRefundId(refundId);
        transactionRepository.save(redemptionTransaction);
        
        // Update order status
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new LoyaltyPointsException(
                        "ORDER_NOT_FOUND",
                        "Order with ID '" + orderId + "' not found"
                ));
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        
        LocalDateTime now = LocalDateTime.now();
        
        log.info("Points refunded successfully. User: {}, Points: {}, Order: {}",
                user.getId(), pointsToRefund, orderId);
        
        return PointRefundResponse.builder()
                .orderId(orderId)
                .userId(user.getId())
                .refundId(refundId)
                .redemptionId(request.getRedemptionId())
                .pointsRefunded(pointsToRefund)
                .newPointBalance(user.getAvailablePoints())
                .refundTimestamp(now)
                .estimatedAvailability(now) // Immediate availability
                .transactionId(refundTransaction.getId().toString())
                .notificationSent(true)
                .build();
    }
    
    private void validateRedemption(User user, PointRedemptionRequest request) {
        // Check minimum points
        if (request.getPointsToRedeem() < MINIMUM_POINTS_FOR_REDEMPTION) {
            throw new LoyaltyPointsException(
                    "INSUFFICIENT_POINT_BALANCE",
                    "Minimum " + MINIMUM_POINTS_FOR_REDEMPTION + " points required for redemption"
            );
        }
        
        // Check maximum points
        if (request.getPointsToRedeem() > MAX_POINTS_PER_TRANSACTION) {
            throw new LoyaltyPointsException(
                    "EXCEEDS_MAX_REDEMPTION",
                    "Cannot redeem more than " + MAX_POINTS_PER_TRANSACTION + " points ($" + MAX_REDEMPTION_VALUE + ") per transaction",
                    Map.of(
                            "requestedPoints", request.getPointsToRedeem(),
                            "maxAllowedPoints", MAX_POINTS_PER_TRANSACTION
                    )
            );
        }
        
        // Check user balance
        if (user.getAvailablePoints() < request.getPointsToRedeem()) {
            throw new LoyaltyPointsException(
                    "INSUFFICIENT_POINT_BALANCE",
                    "Insufficient loyalty points for redemption",
                    Map.of(
                            "requestedPoints", request.getPointsToRedeem(),
                            "availablePoints", user.getAvailablePoints(),
                            "shortfall", request.getPointsToRedeem() - user.getAvailablePoints()
                    )
            );
        }
        
        // Check cart minimum
        if (request.getCartSubtotal().compareTo(MINIMUM_CART_AMOUNT) < 0) {
            throw new LoyaltyPointsException(
                    "CART_MINIMUM_NOT_MET",
                    "Cart subtotal must be at least $" + MINIMUM_CART_AMOUNT + " to redeem points",
                    Map.of(
                            "currentSubtotal", request.getCartSubtotal(),
                            "requiredMinimum", MINIMUM_CART_AMOUNT
                    )
            );
        }
    }
    
    private User findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new LoyaltyPointsException(
                        "USER_NOT_FOUND",
                        "User with ID '" + userId + "' not found"
                ));
    }
    
    private BigDecimal convertPointsToDollars(Integer points) {
        return BigDecimal.valueOf(points)
                .divide(BigDecimal.valueOf(CONVERSION_RATE), 2, RoundingMode.HALF_UP);
    }
    
    private PointRedemptionResponse buildRedemptionResponse(
            Order order, User user, UUID redemptionId, BigDecimal discountApplied) {
        
        return PointRedemptionResponse.builder()
                .orderId(order.getId())
                .userId(user.getId())
                .redemptionId(redemptionId)
                .pointsRedeemed(order.getPointsRedeemed())
                .discountApplied(discountApplied)
                .orderSummary(PointRedemptionResponse.OrderSummary.builder()
                        .productSubtotal(order.getProductSubtotal())
                        .pointDiscount(order.getPointDiscount())
                        .subtotalAfterDiscount(order.getProductSubtotal().add(order.getPointDiscount()))
                        .shippingFee(order.getShippingFee())
                        .taxAmount(order.getTaxAmount())
                        .totalAmount(order.getTotalAmount())
                        .build())
                .paymentBreakdown(PointRedemptionResponse.PaymentBreakdown.builder()
                        .pointsUsed(discountApplied)
                        .secondaryPayment(order.getSecondaryPaymentAmount())
                        .secondaryPaymentMethod(order.getSecondaryPaymentMethod())
                        .build())
                .newPointBalance(user.getAvailablePoints())
                .transactionId(order.getPaymentTransactionId())
                .timestamp(order.getCreatedAt())
                .willEarnPointsOnOrder(order.getWillEarnPoints())
                .build();
    }
    
    private PointTransactionHistoryResponse.PointTransactionDto mapToTransactionDto(
            PointTransaction transaction) {
        return PointTransactionHistoryResponse.PointTransactionDto.builder()
                .transactionId(transaction.getId())
                .type(transaction.getType())
                .points(transaction.getPoints())
                .dollarValue(transaction.getDollarValue())
                .orderId(transaction.getOrderId())
                .timestamp(transaction.getTimestamp())
                .description(transaction.getDescription())
                .expirationDate(transaction.getExpirationDate())
                .build();
    }
}