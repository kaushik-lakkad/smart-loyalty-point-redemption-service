package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.model.PointTransaction;
import com.ecommerce.loyalty.model.User;
import com.ecommerce.loyalty.model.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PointTransactionRepository extends JpaRepository<PointTransaction, UUID> {
    
    Page<PointTransaction> findByUserOrderByTimestampDesc(User user, Pageable pageable);
    
    Page<PointTransaction> findByUserAndTypeOrderByTimestampDesc(
            User user, TransactionType type, Pageable pageable);
    
    @Query("SELECT pt FROM PointTransaction pt WHERE pt.user = :user " +
           "AND pt.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY pt.timestamp DESC")
    Page<PointTransaction> findByUserAndDateRange(
            @Param("user") User user,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    @Query("SELECT pt FROM PointTransaction pt WHERE pt.user = :user " +
           "AND pt.type = :type " +
           "AND pt.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY pt.timestamp DESC")
    Page<PointTransaction> findByUserAndTypeAndDateRange(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    Optional<PointTransaction> findByRedemptionId(UUID redemptionId);
    
    @Query("SELECT pt FROM PointTransaction pt WHERE pt.type = 'EARNED' " +
           "AND pt.expirationDate IS NOT NULL " +
           "AND pt.expirationDate BETWEEN :startDate AND :endDate " +
           "AND pt.isExpired = false")
    List<PointTransaction> findExpiringPoints(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT pt FROM PointTransaction pt WHERE pt.user = :user " +
           "AND pt.type = 'EARNED' " +
           "AND pt.expirationDate IS NOT NULL " +
           "AND pt.expirationDate > :now " +
           "AND pt.isExpired = false " +
           "ORDER BY pt.expirationDate ASC")
    List<PointTransaction> findExpiringPointsByUser(
            @Param("user") User user,
            @Param("now") LocalDateTime now);
}