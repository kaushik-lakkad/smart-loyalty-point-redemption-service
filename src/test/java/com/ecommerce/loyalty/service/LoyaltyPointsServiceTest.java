package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.exception.LoyaltyPointsException;
import com.ecommerce.loyalty.model.Order;
import com.ecommerce.loyalty.model.PointTransaction;
import com.ecommerce.loyalty.model.User;
import com.ecommerce.loyalty.model.enums.PaymentMethodType;
import com.ecommerce.loyalty.model.enums.TransactionType;
import com.ecommerce.loyalty.repository.OrderRepository;
import com.ecommerce.loyalty.repository.PointTransactionRepository;
import com.ecommerce.loyalty.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyPointsServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PointTransactionRepository transactionRepository;
    
    @Mock
    private OrderRepository orderRepository;
    
    @InjectMocks
    private LoyaltyPointsService loyaltyPointsService;
    
    private User testUser;
    private UUID testUserId;
    
    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testUser = User.builder()
                .id(testUserId)
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .totalPoints(2500)
                .availablePoints(2500)
                .active(true)
                .transactions(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    // TC-LR-001: Verify Redeem Points option appears for eligible logged-in user
    @Test
    @DisplayName("TC-LR-001: User with 500+ points should be eligible for redemption")
    void testEligibleUserWithSufficientPoints() {
        // Arrange
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.findExpiringPointsByUser(any(), any())).thenReturn(Collections.emptyList());
        
        // Act
        LoyaltyPointBalanceResponse response = loyaltyPointsService.getPointBalance(testUserId);
        
        // Assert
        assertThat(response.getIsEligibleForRedemption()).isTrue();
        assertThat(response.getAvailablePoints()).isEqualTo(2500);
        assertThat(response.getMinimumRedemptionThreshold()).isEqualTo(500);
    }
    
    // TC-LR-003: Verify Redeem Points option does NOT appear when user has less than 500 points
    @Test
    @DisplayName("TC-LR-003: User with less than 500 points should NOT be eligible")
    void testIneligibleUserWithInsufficientPoints() {
        // Arrange
        testUser.setAvailablePoints(250);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.findExpiringPointsByUser(any(), any())).thenReturn(Collections.emptyList());
        
        // Act
        LoyaltyPointBalanceResponse response = loyaltyPointsService.getPointBalance(testUserId);
        
        // Assert
        assertThat(response.getIsEligibleForRedemption()).isFalse();
        assertThat(response.getAvailablePoints()).isEqualTo(250);
    }
    
    // TC-LR-004: Verify Redeem Points option appears when user has exactly 500 points
    @Test
    @DisplayName("TC-LR-004: User with exactly 500 points should be eligible (boundary)")
    void testEligibleUserWithExactly500Points() {
        // Arrange
        testUser.setAvailablePoints(500);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.findExpiringPointsByUser(any(), any())).thenReturn(Collections.emptyList());
        
        // Act
        LoyaltyPointBalanceResponse response = loyaltyPointsService.getPointBalance(testUserId);
        
        // Assert
        assertThat(response.getIsEligibleForRedemption()).isTrue();
        assertThat(response.getAvailablePoints()).isEqualTo(500);
    }
    
    // TC-LR-005: Verify point to dollar conversion rate (100 points = $1.00)
    @Test
    @DisplayName("TC-LR-005: 1000 points should convert to $10.00")
    void testPointToDollarConversion() {
        // Arrange
        ConversionRequest request = ConversionRequest.builder()
                .pointsToRedeem(1000)
                .cartSubtotal(new BigDecimal("30.00"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        
        // Act
        ConversionResponse response = loyaltyPointsService.calculateConversion(testUserId, request);
        
        // Assert
        assertThat(response.getPointsToRedeem()).isEqualTo(1000);
        assertThat(response.getDollarValue()).isEqualByComparingTo("10.00");
        assertThat(response.getConversionRate()).isEqualTo(100);
        assertThat(response.getRemainingBalance()).isEqualByComparingTo("20.00");
    }
    
    // TC-LR-008: Verify maximum redemption limit of 5,000 points
    @Test
    @DisplayName("TC-LR-008: Should allow redemption of exactly 5000 points")
    void testMaximumRedemptionLimit() {
        // Arrange
        testUser.setAvailablePoints(10000);
        ConversionRequest request = ConversionRequest.builder()
                .pointsToRedeem(5000)
                .cartSubtotal(new BigDecimal("100.00"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        
        // Act
        ConversionResponse response = loyaltyPointsService.calculateConversion(testUserId, request);
        
        // Assert
        assertThat(response.getPointsToRedeem()).isEqualTo(5000);
        assertThat(response.getDollarValue()).isEqualByComparingTo("50.00");
        assertThat(response.getMaxRedemptionLimit()).isEqualTo(5000);
    }
    
    // TC-LR-009: Verify system prevents redemption exceeding 5,000 points
    @Test
    @DisplayName("TC-LR-009: Should reject redemption exceeding 5000 points")
    void testExceedsMaximumRedemption() {
        // Arrange
        testUser.setAvailablePoints(10000);
        ConversionRequest request = ConversionRequest.builder()
                .pointsToRedeem(6000)
                .cartSubtotal(new BigDecimal("100.00"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        
        // Act & Assert
        assertThatThrownBy(() -> loyaltyPointsService.calculateConversion(testUserId, request))
                .isInstanceOf(LoyaltyPointsException.class)
                .hasMessageContaining("Cannot redeem more than 5000 points")
                .hasFieldOrPropertyWithValue("errorCode", "EXCEEDS_MAX_REDEMPTION");
    }
    
    // TC-LR-011: Verify user cannot redeem more points than available balance
    @Test
    @DisplayName("TC-LR-011: Should reject redemption exceeding available balance")
    void testInsufficientPointBalance() {
        // Arrange
        testUser.setAvailablePoints(1500);
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("50.00"))
                .shippingFee(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("2.00"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        
        // Act & Assert
        assertThatThrownBy(() -> loyaltyPointsService.redeemPoints(UUID.randomUUID(), request))
                .isInstanceOf(LoyaltyPointsException.class)
                .hasMessageContaining("Insufficient loyalty points")
                .hasFieldOrPropertyWithValue("errorCode", "INSUFFICIENT_POINT_BALANCE");
    }
    
    // TC-LR-014: Verify points cannot be applied when cart subtotal is below $20.00
    @Test
    @DisplayName("TC-LR-014: Should reject redemption when cart is below $20 minimum")
    void testCartMinimumNotMet() {
        // Arrange
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(1000)
                .cartSubtotal(new BigDecimal("15.00"))
                .shippingFee(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("1.50"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        
        // Act & Assert
        assertThatThrownBy(() -> loyaltyPointsService.redeemPoints(UUID.randomUUID(), request))
                .isInstanceOf(LoyaltyPointsException.class)
                .hasMessageContaining("Cart subtotal must be at least $20.00")
                .hasFieldOrPropertyWithValue("errorCode", "CART_MINIMUM_NOT_MET");
    }
    
    // TC-LR-015: Verify points can be applied when cart subtotal is exactly $20.00
    @Test
    @DisplayName("TC-LR-015: Should allow redemption when cart is exactly $20 (boundary)")
    void testCartExactlyAtMinimum() {
        // Arrange
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(500)
                .cartSubtotal(new BigDecimal("20.00"))
                .shippingFee(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("2.00"))
                .secondaryPaymentMethod(PointRedemptionRequest.SecondaryPaymentMethod.builder()
                        .type(PaymentMethodType.CREDIT_CARD)
                        .cardToken("tok_test")
                        .build())
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        UUID orderId = UUID.randomUUID();
        PointRedemptionResponse response = loyaltyPointsService.redeemPoints(orderId, request);
        
        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getPointsRedeemed()).isEqualTo(500);
        assertThat(response.getDiscountApplied()).isEqualByComparingTo("5.00");
    }
    
    // TC-LR-017: Verify partial payment flow when points don't cover full balance
    @Test
    @DisplayName("TC-LR-017: Should handle partial payment with secondary method")
    void testPartialPaymentFlow() {
        // Arrange
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("50.00"))
                .shippingFee(new BigDecimal("10.00"))
                .taxAmount(new BigDecimal("5.00"))
                .secondaryPaymentMethod(PointRedemptionRequest.SecondaryPaymentMethod.builder()
                        .type(PaymentMethodType.CREDIT_CARD)
                        .cardToken("tok_visa_4242")
                        .build())
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        UUID orderId = UUID.randomUUID();
        PointRedemptionResponse response = loyaltyPointsService.redeemPoints(orderId, request);
        
        // Assert
        assertThat(response.getPointsRedeemed()).isEqualTo(2000);
        assertThat(response.getDiscountApplied()).isEqualByComparingTo("20.00");
        assertThat(response.getOrderSummary().getProductSubtotal()).isEqualByComparingTo("50.00");
        assertThat(response.getOrderSummary().getSubtotalAfterDiscount()).isEqualByComparingTo("30.00");
        assertThat(response.getPaymentBreakdown().getSecondaryPaymentMethod()).isEqualTo("CREDIT_CARD");
        assertThat(response.getWillEarnPointsOnOrder()).isFalse(); // BR-03
    }
    
    // TC-LR-020: Verify points refund when order is canceled
    @Test
    @DisplayName("TC-LR-020: Should refund points when order is canceled")
    void testPointsRefundOnCancellation() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        UUID redemptionId = UUID.randomUUID();
        
        testUser.setAvailablePoints(500); // After redemption of 2000 points
        
        PointTransaction redemptionTransaction = PointTransaction.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .type(TransactionType.REDEEMED)
                .points(-2000)
                .dollarValue(new BigDecimal("-20.00"))
                .redemptionId(redemptionId)
                .orderId(orderId)
                .build();
        
        Order order = Order.builder()
                .id(orderId)
                .user(testUser)
                .pointsRedeemed(2000)
                .redemptionId(redemptionId)
                .build();
        
        PointRefundRequest request = PointRefundRequest.builder()
                .userId(testUserId)
                .redemptionId(redemptionId)
                .cancellationReason("Customer requested cancellation")
                .build();
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.findByRedemptionId(redemptionId)).thenReturn(Optional.of(redemptionTransaction));
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        PointRefundResponse response = loyaltyPointsService.refundPoints(orderId, request);
        
        // Assert
        assertThat(response.getPointsRefunded()).isEqualTo(2000);
        assertThat(response.getNewPointBalance()).isEqualTo(2500); // 500 + 2000
        assertThat(response.getNotificationSent()).isTrue();
        verify(transactionRepository, times(2)).save(any()); // Save refund transaction and update redemption
    }
    
    // TC-LR-023: Verify points cannot be used to pay for shipping fees
    @Test
    @DisplayName("TC-LR-023: Points should only apply to product subtotal, not shipping")
    void testPointsDoNotCoverShipping() {
        // Arrange
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(2000) // $20 discount
                .cartSubtotal(new BigDecimal("30.00"))
                .shippingFee(new BigDecimal("10.00"))
                .taxAmount(new BigDecimal("3.00"))
                .secondaryPaymentMethod(PointRedemptionRequest.SecondaryPaymentMethod.builder()
                        .type(PaymentMethodType.CREDIT_CARD)
                        .cardToken("tok_test")
                        .build())
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        UUID orderId = UUID.randomUUID();
        PointRedemptionResponse response = loyaltyPointsService.redeemPoints(orderId, request);
        
        // Assert - Shipping and tax should not be discounted
        assertThat(response.getOrderSummary().getShippingFee()).isEqualByComparingTo("10.00");
        assertThat(response.getOrderSummary().getTaxAmount()).isEqualByComparingTo("3.00");
        // Total = (30 - 20) + 10 + 3 = 23.00
        assertThat(response.getOrderSummary().getTotalAmount()).isEqualByComparingTo("23.00");
    }
    
    // TC-LR-027: Verify no points are earned when points are redeemed in transaction
    @Test
    @DisplayName("TC-LR-027: Should not earn points when redeeming points")
    void testNoPointsEarnedWhenRedeeming() {
        // Arrange
        PointRedemptionRequest request = PointRedemptionRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("100.00"))
                .shippingFee(new BigDecimal("10.00"))
                .taxAmount(new BigDecimal("8.00"))
                .secondaryPaymentMethod(PointRedemptionRequest.SecondaryPaymentMethod.builder()
                        .type(PaymentMethodType.CREDIT_CARD)
                        .cardToken("tok_test")
                        .build())
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        
        // Act
        UUID orderId = UUID.randomUUID();
        PointRedemptionResponse response = loyaltyPointsService.redeemPoints(orderId, request);
        
        // Assert - BR-03: No points earned on this transaction
        assertThat(response.getWillEarnPointsOnOrder()).isFalse();
    }
    
    @Test
    @DisplayName("Should throw exception when user not found")
    void testUserNotFound() {
        // Arrange
        UUID nonExistentUserId = UUID.randomUUID();
        when(userRepository.findById(nonExistentUserId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> loyaltyPointsService.getPointBalance(nonExistentUserId))
                .isInstanceOf(LoyaltyPointsException.class)
                .hasMessageContaining("User with ID")
                .hasFieldOrPropertyWithValue("errorCode", "USER_NOT_FOUND");
    }
    
    @Test
    @DisplayName("Should retrieve transaction history with pagination")
    void testGetTransactionHistory() {
        // Arrange
        List<PointTransaction> transactions = Arrays.asList(
                PointTransaction.builder()
                        .id(UUID.randomUUID())
                        .user(testUser)
                        .type(TransactionType.REDEEMED)
                        .points(-2000)
                        .dollarValue(new BigDecimal("-20.00"))
                        .description("Points redeemed")
                        .timestamp(LocalDateTime.now())
                        .build(),
                PointTransaction.builder()
                        .id(UUID.randomUUID())
                        .user(testUser)
                        .type(TransactionType.EARNED)
                        .points(500)
                        .description("Points earned")
                        .timestamp(LocalDateTime.now())
                        .build()
        );
        
        Page<PointTransaction> page = new PageImpl<>(transactions);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(transactionRepository.findByUserOrderByTimestampDesc(any(User.class), any(Pageable.class)))
                .thenReturn(page);
        
        // Act
        PointTransactionHistoryResponse response = loyaltyPointsService.getTransactionHistory(
                testUserId, null, null, null, 1, 20);
        
        // Assert
        assertThat(response.getTransactions()).hasSize(2);
        assertThat(response.getPagination().getCurrentPage()).isEqualTo(1);
        assertThat(response.getPagination().getTotalTransactions()).isEqualTo(2);
    }
}