package com.example.InvestCS.repository;

import com.example.InvestCS.entity.PriceHistory;
import com.example.InvestCS.entity.Skin;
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
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    
    
    Page<PriceHistory> findBySkin(Skin skin, Pageable pageable);
    
    
    List<PriceHistory> findBySkin(Skin skin);
    
    
    List<PriceHistory> findBySkinOrderByRecordedAtDesc(Skin skin);
    
    
    @Query("SELECT p FROM PriceHistory p WHERE p.skin = :skin ORDER BY p.recordedAt DESC LIMIT 1")
    Optional<PriceHistory> findLatestBySkin(@Param("skin") Skin skin);
    
    
    @Query("SELECT p FROM PriceHistory p WHERE p.skin = :skin AND p.source = :source " +
           "ORDER BY p.recordedAt DESC LIMIT 1")
    Optional<PriceHistory> findLatestBySkinAndSource(@Param("skin") Skin skin, @Param("source") String source);
    
    
    Page<PriceHistory> findBySource(String source, Pageable pageable);
    
    
    List<PriceHistory> findBySkinAndRecordedAtBetween(Skin skin, LocalDateTime startDate, LocalDateTime endDate);
    
    
    List<PriceHistory> findBySkinAndPriceGreaterThan(Skin skin, BigDecimal minPrice);
    
    
    List<PriceHistory> findBySkinAndPriceLessThan(Skin skin, BigDecimal maxPrice);
    
    
    @Query("SELECT AVG(p.price) FROM PriceHistory p WHERE p.skin.id = :skinId")
    BigDecimal calculateAveragePrice(@Param("skinId") Long skinId);
    
    
    @Query("SELECT AVG(p.price) FROM PriceHistory p WHERE p.skin.id = :skinId AND p.source = :source")
    BigDecimal calculateAveragePriceBySource(@Param("skinId") Long skinId, @Param("source") String source);
    
    
    @Query("SELECT p FROM PriceHistory p WHERE p.skin = :skin ORDER BY p.price DESC LIMIT 1")
    Optional<PriceHistory> findHighestPriceBySkin(@Param("skin") Skin skin);
    
    
    @Query("SELECT p FROM PriceHistory p WHERE p.skin = :skin ORDER BY p.price ASC LIMIT 1")
    Optional<PriceHistory> findLowestPriceBySkin(@Param("skin") Skin skin);
    
    
    long countBySkin(Skin skin);
    
    
    long countBySource(String source);
    
    
    void deleteByRecordedAtBefore(LocalDateTime cutoffDate);
    
    
    @Query("SELECT DISTINCT p.source FROM PriceHistory p ORDER BY p.source")
    List<String> findDistinctSources();
    
    
    @Query("SELECT p FROM PriceHistory p WHERE p.skin = :skin " +
           "AND p.recordedAt >= :cutoffTime ORDER BY p.recordedAt DESC")
    List<PriceHistory> findRecentPriceChanges(@Param("skin") Skin skin, 
                                            @Param("cutoffTime") LocalDateTime cutoffTime);
}

