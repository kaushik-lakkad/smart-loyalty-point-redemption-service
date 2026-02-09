package com.ecommerce.loyalty.dto;

import com.ecommerce.loyalty.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointTransactionHistoryResponse {
    private UUID userId;
    private List<PointTransactionDto> transactions;
    private PaginationInfo pagination;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PointTransactionDto {
        private UUID transactionId;
        private TransactionType type;
        private Integer points;
        private BigDecimal dollarValue;
        private UUID orderId;
        private LocalDateTime timestamp;
        private String description;
        private LocalDateTime expirationDate;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationInfo {
        private Integer currentPage;
        private Integer pageSize;
        private Long totalTransactions;
        private Integer totalPages;
    }
}