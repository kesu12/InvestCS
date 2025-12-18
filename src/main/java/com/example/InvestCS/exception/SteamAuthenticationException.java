package com.example.InvestCS.exception;


public class SteamAuthenticationException extends RuntimeException {
    
    public SteamAuthenticationException(String message) {
        super(message);
    }
    
    public SteamAuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}

