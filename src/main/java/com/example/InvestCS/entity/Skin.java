package com.example.InvestCS.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "skins")
@Data
public class Skin {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 500)
    @NotBlank(message = "Skin name cannot be blank")
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 50)
    @NotNull(message = "Item type cannot be null")
    private ItemType itemType;
    
    @Column(name = "weapon_type", length = 100)
    private String weaponType; 
    
    @Column(name = "skin_name", length = 255)
    private String skinName;   
    
    @Column(length = 50)
    private String rarity;     
    
    @Column(length = 50)
    private String exterior;   
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @Column(name = "market_hash_name", length = 500)
    private String marketHashName;
    
    
    @Column(name = "has_float", nullable = false)
    private Boolean hasFloat = false;    
    
    @Column(name = "has_pattern", nullable = false)
    private Boolean hasPattern = false;  
    
    @Column(name = "has_wear", nullable = false)
    private Boolean hasWear = false;     
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "skin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PortfolioItem> portfolioItems = new ArrayList<>();
    
    @OneToMany(mappedBy = "skin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PriceHistory> priceHistory = new ArrayList<>();
    
    
    public Skin() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Skin(String name, ItemType itemType) {
        this();
        this.name = name;
        this.itemType = itemType;
        updateCapabilityFlags();
    }
    
    
    @PrePersist
    @PreUpdate
    private void updateCapabilityFlags() {
        if (itemType != null) {
            this.hasFloat = itemType.hasFloat();
            this.hasPattern = itemType.hasPattern();
            this.hasWear = itemType.hasWear();
        }
    }
    
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public ItemType getItemType() {
        return itemType;
    }
    
    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
        updateCapabilityFlags();
    }
    
    public String getWeaponType() {
        return weaponType;
    }
    
    public void setWeaponType(String weaponType) {
        this.weaponType = weaponType;
    }
    
    public String getSkinName() {
        return skinName;
    }
    
    public void setSkinName(String skinName) {
        this.skinName = skinName;
    }
    
    public String getRarity() {
        return rarity;
    }
    
    public void setRarity(String rarity) {
        this.rarity = rarity;
    }
    
    public String getExterior() {
        return exterior;
    }
    
    public void setExterior(String exterior) {
        this.exterior = exterior;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getMarketHashName() {
        return marketHashName;
    }
    
    public void setMarketHashName(String marketHashName) {
        this.marketHashName = marketHashName;
    }
    
    public Boolean getHasFloat() {
        return hasFloat;
    }
    
    public void setHasFloat(Boolean hasFloat) {
        this.hasFloat = hasFloat;
    }
    
    public Boolean getHasPattern() {
        return hasPattern;
    }
    
    public void setHasPattern(Boolean hasPattern) {
        this.hasPattern = hasPattern;
    }
    
    public Boolean getHasWear() {
        return hasWear;
    }
    
    public void setHasWear(Boolean hasWear) {
        this.hasWear = hasWear;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<PortfolioItem> getPortfolioItems() {
        return portfolioItems;
    }
    
    public void setPortfolioItems(List<PortfolioItem> portfolioItems) {
        this.portfolioItems = portfolioItems;
    }
    
    public List<PriceHistory> getPriceHistory() {
        return priceHistory;
    }
    
    public void setPriceHistory(List<PriceHistory> priceHistory) {
        this.priceHistory = priceHistory;
    }
    
    
    public boolean canHaveFloat() {
        return Boolean.TRUE.equals(hasFloat);
    }
    
    public boolean canHavePattern() {
        return Boolean.TRUE.equals(hasPattern);
    }
    
    public boolean canHaveWear() {
        return Boolean.TRUE.equals(hasWear);
    }
    
    public boolean canHaveStickers() {
        return itemType != null && itemType.canHaveStickers();
    }
    
    public boolean canHavePatches() {
        return itemType != null && itemType.canHavePatches();
    }
    
    @Override
    public String toString() {
        return "Skin{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", itemType=" + itemType +
                ", weaponType='" + weaponType + '\'' +
                ", skinName='" + skinName + '\'' +
                '}';
    }
}

