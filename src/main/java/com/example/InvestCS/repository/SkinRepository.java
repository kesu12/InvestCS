package com.example.InvestCS.repository;

import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.entity.Skin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkinRepository extends JpaRepository<Skin, Long> {
    
    
    Optional<Skin> findByName(String name);
    
    
    Optional<Skin> findByMarketHashName(String marketHashName);
    
    
    @Query("SELECT s FROM Skin s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY s.name")
    Page<Skin> findByNameContainingIgnoreCase(@Param("name") String name, Pageable pageable);
    
    
    @Query("SELECT s FROM Skin s WHERE " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.skinName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.weaponType) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "ORDER BY " +
           "CASE WHEN LOWER(s.name) LIKE LOWER(CONCAT(:searchTerm, '%')) THEN 1 " +
           "     WHEN LOWER(s.skinName) LIKE LOWER(CONCAT(:searchTerm, '%')) THEN 2 " +
           "     WHEN LOWER(s.weaponType) LIKE LOWER(CONCAT(:searchTerm, '%')) THEN 3 " +
           "     ELSE 4 END, s.name")
    Page<Skin> searchByNameOrSkinName(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    
    Page<Skin> findByItemType(ItemType itemType, Pageable pageable);
    
    
    Page<Skin> findByWeaponTypeIgnoreCase(String weaponType, Pageable pageable);
    
    
    Page<Skin> findByRarityIgnoreCase(String rarity, Pageable pageable);
    
    
    Page<Skin> findByHasFloatTrue(Pageable pageable);
    
    
    Page<Skin> findByHasPatternTrue(Pageable pageable);
    
    
    @Query("SELECT s FROM Skin s WHERE s.itemType = :itemType AND " +
           "(LOWER(s.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.skinName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.weaponType) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY s.name")
    Page<Skin> findByItemTypeAndSearchTerm(@Param("itemType") ItemType itemType, 
                                          @Param("searchTerm") String searchTerm, 
                                          Pageable pageable);
    
    
    long countByItemType(ItemType itemType);
    
    
    @Query("SELECT DISTINCT s.weaponType FROM Skin s WHERE s.weaponType IS NOT NULL ORDER BY s.weaponType")
    List<String> findDistinctWeaponTypes();
    
    
    @Query("SELECT DISTINCT s.rarity FROM Skin s WHERE s.rarity IS NOT NULL ORDER BY s.rarity")
    List<String> findDistinctRarities();
}

