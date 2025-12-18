package com.example.InvestCS.repository;

import com.example.InvestCS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    
    Optional<User> findBySteamId(String steamId);
    
    
    boolean existsBySteamId(String steamId);
    
    
    @Query("SELECT u FROM User u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%'))")
    List<User> findByUsernameContainingIgnoreCase(@Param("username") String username);
    
    
    List<User> findByLastLoginAtAfter(LocalDateTime date);
    
    
    List<User> findByCreatedAtAfter(LocalDateTime date);
    
    
    @Query("SELECT COUNT(u) FROM User u")
    long countAllUsers();
    
    
    @Query("SELECT DISTINCT u FROM User u JOIN u.portfolioItems p")
    List<User> findUsersWithPortfolioItems();
}

