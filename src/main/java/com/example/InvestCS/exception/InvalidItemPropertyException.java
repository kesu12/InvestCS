package com.example.InvestCS.exception;


public class InvalidItemPropertyException extends RuntimeException {
    
    public InvalidItemPropertyException(String message) {
        super(message);
    }
    
    public static InvalidItemPropertyException floatNotSupported(String itemType) {
        return new InvalidItemPropertyException(
            "Float value is not supported for item type: " + itemType);
    }
    
    public static InvalidItemPropertyException patternNotSupported(String itemType) {
        return new InvalidItemPropertyException(
            "Pattern index is not supported for item type: " + itemType);
    }
    
    public static InvalidItemPropertyException invalidFloatRange(double floatValue) {
        return new InvalidItemPropertyException(
            "Float value must be between 0.0 and 1.0, got: " + floatValue);
    }
    
    public static InvalidItemPropertyException invalidStickerWear(double wear) {
        return new InvalidItemPropertyException(
            "Sticker wear must be between 0.0 and 1.0, got: " + wear);
    }
    
    public static InvalidItemPropertyException invalidStickerPosition(int position) {
        return new InvalidItemPropertyException(
            "Sticker position must be between 0 and 4, got: " + position);
    }
}

