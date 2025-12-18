package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public class SteamMarketPriceDto {
    
    @JsonProperty("success")
    private Boolean success;
    
    @JsonProperty("lowest_price")
    private String lowestPrice;
    
    @JsonProperty("volume")
    private String volume;
    
    @JsonProperty("median_price")
    private String medianPrice;
    
    public Boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public String getLowestPrice() {
        return lowestPrice;
    }
    
    public void setLowestPrice(String lowestPrice) {
        this.lowestPrice = lowestPrice;
    }
    
    public String getVolume() {
        return volume;
    }
    
    public void setVolume(String volume) {
        this.volume = volume;
    }
    
    public String getMedianPrice() {
        return medianPrice;
    }
    
    public void setMedianPrice(String medianPrice) {
        this.medianPrice = medianPrice;
    }
}

