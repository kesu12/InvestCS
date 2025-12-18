package com.example.InvestCS.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.steam")
public class SteamConfig {
    
    private String apiKey;
    private String openidUrl;
    private String apiUrl;
    
    public String getApiKey() {
        return apiKey;
    }
    
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
    
    public String getOpenidUrl() {
        return openidUrl;
    }
    
    public void setOpenidUrl(String openidUrl) {
        this.openidUrl = openidUrl;
    }
    
    public String getApiUrl() {
        return apiUrl;
    }
    
    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }
}

