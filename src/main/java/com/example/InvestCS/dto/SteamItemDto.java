package com.example.InvestCS.dto;

import java.math.BigDecimal;


public class SteamItemDto {
    
    private String name;
    private String marketHashName;
    private String type;
    private String rarity;
    private String exterior;
    private Integer quantity;
    private BigDecimal floatValue;
    private Integer patternIndex;
    private Boolean tradable;
    private Boolean marketable;
    private String itemType; 
    
    public SteamItemDto() {}
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getMarketHashName() {
        return marketHashName;
    }
    
    public void setMarketHashName(String marketHashName) {
        this.marketHashName = marketHashName;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getFloatValue() {
        return floatValue;
    }
    
    public void setFloatValue(BigDecimal floatValue) {
        this.floatValue = floatValue;
    }
    
    public Integer getPatternIndex() {
        return patternIndex;
    }
    
    public void setPatternIndex(Integer patternIndex) {
        this.patternIndex = patternIndex;
    }
    
    public Boolean getTradable() {
        return tradable;
    }
    
    public void setTradable(Boolean tradable) {
        this.tradable = tradable;
    }
    
    public Boolean getMarketable() {
        return marketable;
    }
    
    public void setMarketable(Boolean marketable) {
        this.marketable = marketable;
    }
    
    public String getItemType() {
        return itemType;
    }
    
    public void setItemType(String itemType) {
        this.itemType = itemType;
    }
}

