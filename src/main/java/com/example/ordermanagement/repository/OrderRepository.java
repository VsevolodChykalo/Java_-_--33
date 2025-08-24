package com.example.ordermanagement.repository;

import com.example.ordermanagement.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Basic queries
    List<Order> findByCustomerUserId(Long customerId);
    
    Page<Order> findByCustomerUserId(Long customerId, Pageable pageable);
    
    List<Order> findByStatus(String status);
    
    Page<Order> findByStatus(String status, Pageable pageable);
    
    List<Order> findByCustomerUserIdAndStatus(Long customerId, String status);
    
    // Date range queries
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :since")
    List<Order> findOrdersSince(@Param("since") LocalDateTime since);
    
    // Amount queries
    @Query("SELECT o FROM Order o WHERE o.totalAmount BETWEEN :minAmount AND :maxAmount")
    List<Order> findByTotalAmountBetween(@Param("minAmount") BigDecimal minAmount, 
                                        @Param("maxAmount") BigDecimal maxAmount);
    
    @Query("SELECT o FROM Order o WHERE o.totalAmount >= :minAmount")
    List<Order> findByTotalAmountGreaterThan(@Param("minAmount") BigDecimal minAmount);
    
    // Statistics queries
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") String status);
    
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> getOrderCountByStatus();
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate >= :since")
    Long countOrdersSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED'")
    BigDecimal getTotalRevenue();
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate >= :since AND o.status != 'CANCELLED'")
    BigDecimal getRevenueSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED'")
    BigDecimal getAverageOrderValue();
    
    // Customer statistics
    @Query("SELECT o.customer.userId, COUNT(o) FROM Order o GROUP BY o.customer.userId ORDER BY COUNT(o) DESC")
    List<Object[]> getTopCustomersByOrderCount();
    
    @Query("SELECT o.customer.userId, SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED' " +
           "GROUP BY o.customer.userId ORDER BY SUM(o.totalAmount) DESC")
    List<Object[]> getTopCustomersByRevenue();
    
    // Recent orders
    @Query("SELECT o FROM Order o ORDER BY o.orderDate DESC")
    Page<Order> findRecentOrders(Pageable pageable);
    
    // Fetch all orders with related entities
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.customer " +
           "LEFT JOIN FETCH o.items oi " +
           "LEFT JOIN FETCH oi.product " +
           "ORDER BY o.orderDate DESC")
    List<Order> findAllWithRelatedEntities();
    
    @Query("SELECT o FROM Order o WHERE o.customer.userId = :customerId ORDER BY o.orderDate DESC")
    Page<Order> findRecentOrdersByCustomer(@Param("customerId") Long customerId, Pageable pageable);
    
    // Search
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.customer " +
           "LEFT JOIN FETCH o.items oi " +
           "LEFT JOIN FETCH oi.product " +
           "WHERE CAST(o.orderId AS string) LIKE CONCAT('%', :searchTerm, '%') OR " +
           "LOWER(o.customer.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(o.customer.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(o.status) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Order> searchOrders(@Param("searchTerm") String searchTerm);
    
    // Update operations
    @Modifying
    @Query("UPDATE Order o SET o.status = :status WHERE o.orderId = :orderId")
    void updateStatus(@Param("orderId") Long orderId, @Param("status") String status);
    
    @Modifying
    @Query("UPDATE Order o SET o.totalAmount = :amount WHERE o.orderId = :orderId")
    void updateTotalAmount(@Param("orderId") Long orderId, @Param("amount") BigDecimal amount);
}
