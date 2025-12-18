package com.example.InvestCS.exception;


public class SkinNotFoundException extends RuntimeException {
    
    public SkinNotFoundException(String message) {
        super(message);
    }
    
    public SkinNotFoundException(Long skinId) {
        super("Skin not found with id: " + skinId);
    }
}

