package com.example.InvestCS.exception;


public class PortfolioItemNotFoundException extends RuntimeException {
    
    public PortfolioItemNotFoundException(String message) {
        super(message);
    }
    
    public PortfolioItemNotFoundException(Long itemId) {
        super("Portfolio item not found with id: " + itemId);
    }
}

