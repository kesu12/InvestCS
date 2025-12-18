package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class UserInfoDto {
    
    @JsonProperty("steam_id")
    private String steamId;
    
    @JsonProperty("username")
    private String username;
    
    @JsonProperty("avatar_url")
    private String avatarUrl;
    
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonProperty("last_login_at")
    private LocalDateTime lastLoginAt;
}

