package com.example.InvestCS.exception;


public class UnauthorizedAccessException extends RuntimeException {
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
    
    public static UnauthorizedAccessException portfolioItemAccess(Long itemId, String userId) {
        return new UnauthorizedAccessException(
            "User " + userId + " is not authorized to access portfolio item " + itemId);
    }
}

