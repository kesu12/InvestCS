package com.example.InvestCS.repository;

import com.example.InvestCS.entity.PortfolioItem;
import com.example.InvestCS.entity.Skin;
import com.example.InvestCS.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioItemRepository extends JpaRepository<PortfolioItem, Long> {
    
    
    Page<PortfolioItem> findByUser(User user, Pageable pageable);
    
    
    List<PortfolioItem> findByUser(User user);
    
    
    Optional<PortfolioItem> findByUserAndSkin(User user, Skin skin);
    
    
    Page<PortfolioItem> findByUserId(Long userId, Pageable pageable);
    
    
    List<PortfolioItem> findByUserId(Long userId);
    
    
    @Query("SELECT COALESCE(SUM(" +
           "CASE WHEN p.useMarketPrice = true AND p.marketPrice IS NOT NULL " +
           "     THEN p.marketPrice * p.quantity " +
           "     WHEN p.customPrice IS NOT NULL " +
           "     THEN p.customPrice * p.quantity " +
           "     ELSE 0 END), 0) " +
           "FROM PortfolioItem p WHERE p.user.id = :userId")
    BigDecimal calculateTotalPortfolioValue(@Param("userId") Long userId);
    
    
    long countByUserId(Long userId);
    
    
    @Query("SELECT p FROM PortfolioItem p WHERE p.user = :user AND p.customPrice IS NOT NULL")
    List<PortfolioItem> findByUserWithCustomPrices(@Param("user") User user);
    
    
    @Query("SELECT p FROM PortfolioItem p WHERE p.user = :user AND p.useMarketPrice = true")
    List<PortfolioItem> findByUserUsingMarketPrices(@Param("user") User user);
    
    
    @Query("SELECT p FROM PortfolioItem p WHERE p.user = :user AND p.floatValue IS NOT NULL")
    List<PortfolioItem> findByUserWithFloatValues(@Param("user") User user);
    
    
    @Query("SELECT p FROM PortfolioItem p WHERE p.user = :user AND p.stattrakKills IS NOT NULL")
    List<PortfolioItem> findByUserWithStatTrak(@Param("user") User user);
    
    
    List<PortfolioItem> findByUserAndSouvenirTrue(User user);
    
    
    List<PortfolioItem> findByUserAndAddedAtAfter(User user, LocalDateTime date);
    
    
    @Query("SELECT p FROM PortfolioItem p WHERE p.user = :user AND " +
           "LOWER(p.skin.name) LIKE LOWER(CONCAT('%', :skinName, '%'))")
    List<PortfolioItem> findByUserAndSkinNameContaining(@Param("user") User user, 
                                                       @Param("skinName") String skinName);
    

    
    
    @Query("SELECT p FROM PortfolioItem p WHERE p.user = :user AND " +
           "(CASE WHEN p.useMarketPrice = true AND p.marketPrice IS NOT NULL " +
           "      THEN p.marketPrice * p.quantity " +
           "      WHEN p.customPrice IS NOT NULL " +
           "      THEN p.customPrice * p.quantity " +
           "      ELSE 0 END) >= :minValue")
    List<PortfolioItem> findByUserWithValueAbove(@Param("user") User user, 
                                                @Param("minValue") BigDecimal minValue);
    
    
    void deleteByUser(User user);
    
    
    boolean existsByUserAndSkin(User user, Skin skin);
}

