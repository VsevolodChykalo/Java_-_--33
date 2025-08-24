package com.example.ordermanagement.repository;

import com.example.ordermanagement.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Basic queries
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailAndActiveTrue(String email);
    
    List<User> findByRole(String role);
    
    List<User> findByActiveTrue();
    
    boolean existsByEmail(String email);
    
    // Search queries
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "u.active = true")
    List<User> searchActiveUsers(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    // Statistics queries
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.active = true")
    Long countByRoleAndActiveTrue(@Param("role") String role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :since")
    Long countUsersCreatedSince(@Param("since") LocalDateTime since);
    
    // Admin queries
    @Query("SELECT u FROM User u WHERE u.role = 'ADMIN' AND u.active = true")
    List<User> findActiveAdmins();
    
    // Soft delete
    @Modifying
    @Query("UPDATE User u SET u.active = false WHERE u.userId = :userId")
    void softDeleteById(@Param("userId") Long userId);
    
    @Modifying
    @Query("UPDATE User u SET u.active = true WHERE u.userId = :userId")
    void reactivateById(@Param("userId") Long userId);
}
