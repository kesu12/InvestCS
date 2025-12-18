package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;


public class SteamInventoryDto {
    
    @JsonProperty("assets")
    private List<Asset> assets;
    
    @JsonProperty("descriptions")
    private List<Description> descriptions;
    
    @JsonProperty("success")
    private Integer success;
    
    public List<Asset> getAssets() {
        return assets;
    }
    
    public void setAssets(List<Asset> assets) {
        this.assets = assets;
    }
    
    public List<Description> getDescriptions() {
        return descriptions;
    }
    
    public void setDescriptions(List<Description> descriptions) {
        this.descriptions = descriptions;
    }
    
    public Integer getSuccess() {
        return success;
    }
    
    public void setSuccess(Integer success) {
        this.success = success;
    }
    
    public static class Asset {
        @JsonProperty("appid")
        private String appId;
        
        @JsonProperty("contextid")
        private String contextId;
        
        @JsonProperty("assetid")
        private String assetId;
        
        @JsonProperty("classid")
        private String classId;
        
        @JsonProperty("instanceid")
        private String instanceId;
        
        @JsonProperty("amount")
        private String amount;
        
        
        public String getAppId() { return appId; }
        public void setAppId(String appId) { this.appId = appId; }
        
        public String getContextId() { return contextId; }
        public void setContextId(String contextId) { this.contextId = contextId; }
        
        public String getAssetId() { return assetId; }
        public void setAssetId(String assetId) { this.assetId = assetId; }
        
        public String getClassId() { return classId; }
        public void setClassId(String classId) { this.classId = classId; }
        
        public String getInstanceId() { return instanceId; }
        public void setInstanceId(String instanceId) { this.instanceId = instanceId; }
        
        public String getAmount() { return amount; }
        public void setAmount(String amount) { this.amount = amount; }
    }
    
    public static class Description {
        @JsonProperty("appid")
        private String appId;
        
        @JsonProperty("classid")
        private String classId;
        
        @JsonProperty("instanceid")
        private String instanceId;
        
        @JsonProperty("name")
        private String name;
        
        @JsonProperty("market_hash_name")
        private String marketHashName;
        
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("tradable")
        private Integer tradable;
        
        @JsonProperty("marketable")
        private Integer marketable;
        
        @JsonProperty("tags")
        private List<Tag> tags;
        
        @JsonProperty("descriptions")
        private List<ItemDescription> itemDescriptions;
        
        
        public String getAppId() { return appId; }
        public void setAppId(String appId) { this.appId = appId; }
        
        public String getClassId() { return classId; }
        public void setClassId(String classId) { this.classId = classId; }
        
        public String getInstanceId() { return instanceId; }
        public void setInstanceId(String instanceId) { this.instanceId = instanceId; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getMarketHashName() { return marketHashName; }
        public void setMarketHashName(String marketHashName) { this.marketHashName = marketHashName; }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public Integer getTradable() { return tradable; }
        public void setTradable(Integer tradable) { this.tradable = tradable; }
        
        public Integer getMarketable() { return marketable; }
        public void setMarketable(Integer marketable) { this.marketable = marketable; }
        
        public List<Tag> getTags() { return tags; }
        public void setTags(List<Tag> tags) { this.tags = tags; }
        
        public List<ItemDescription> getItemDescriptions() { return itemDescriptions; }
        public void setItemDescriptions(List<ItemDescription> itemDescriptions) { this.itemDescriptions = itemDescriptions; }
    }
    
    public static class Tag {
        @JsonProperty("category")
        private String category;
        
        @JsonProperty("internal_name")
        private String internalName;
        
        @JsonProperty("localized_category_name")
        private String localizedCategoryName;
        
        @JsonProperty("localized_tag_name")
        private String localizedTagName;
        
        
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        
        public String getInternalName() { return internalName; }
        public void setInternalName(String internalName) { this.internalName = internalName; }
        
        public String getLocalizedCategoryName() { return localizedCategoryName; }
        public void setLocalizedCategoryName(String localizedCategoryName) { this.localizedCategoryName = localizedCategoryName; }
        
        public String getLocalizedTagName() { return localizedTagName; }
        public void setLocalizedTagName(String localizedTagName) { this.localizedTagName = localizedTagName; }
    }
    
    public static class ItemDescription {
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("value")
        private String value;
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }
}

