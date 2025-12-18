package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public class SteamUserDto {
    
    @JsonProperty("steamid")
    private String steamId;
    
    @JsonProperty("personaname")
    private String username;
    
    @JsonProperty("avatar")
    private String avatarUrl;
    
    @JsonProperty("avatarfull")
    private String avatarFullUrl;
    
    @JsonProperty("profileurl")
    private String profileUrl;
    
    public SteamUserDto() {}
    
    public String getSteamId() {
        return steamId;
    }
    
    public void setSteamId(String steamId) {
        this.steamId = steamId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getAvatarUrl() {
        return avatarUrl;
    }
    
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    
    public String getAvatarFullUrl() {
        return avatarFullUrl;
    }
    
    public void setAvatarFullUrl(String avatarFullUrl) {
        this.avatarFullUrl = avatarFullUrl;
    }
    
    public String getProfileUrl() {
        return profileUrl;
    }
    
    public void setProfileUrl(String profileUrl) {
        this.profileUrl = profileUrl;
    }
}

