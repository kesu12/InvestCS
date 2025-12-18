package com.example.InvestCS.exception;


public class SteamApiException extends RuntimeException {
    
    public SteamApiException(String message) {
        super(message);
    }
    
    public SteamApiException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static SteamApiException inventoryUnavailable(String steamId) {
        return new SteamApiException("Steam inventory is not available for user: " + steamId);
    }
    
    public static SteamApiException priceUnavailable(String itemName) {
        return new SteamApiException("Market price is not available for item: " + itemName);
    }
    
    public static SteamApiException rateLimitExceeded() {
        return new SteamApiException("Steam API rate limit exceeded. Please try again later.");
    }
}

