package com.example.InvestCS.entity;


public enum ItemType {
    WEAPON,      
    KNIFE,       
    GLOVE,       
    STICKER,     
    GRAFFITI,    
    CASE,        
    KEY,         
    MUSIC_KIT,   
    AGENT,       
    PATCH;       
    
    
    public boolean hasFloat() {
        return this == WEAPON || this == KNIFE || this == GLOVE;
    }
    
    
    public boolean hasPattern() {
        return this == WEAPON || this == KNIFE;
    }
    
    
    public boolean hasWear() {
        return this == WEAPON || this == KNIFE || this == GLOVE;
    }
    
    
    public boolean canHaveStickers() {
        return this == WEAPON || this == KNIFE;
    }
    
    
    public boolean canHavePatches() {
        return this == AGENT;
    }
}

