package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"accessToken", "refreshToken"})
@EqualsAndHashCode
public class AuthenticationResponse {
    
    @JsonProperty("access_token")
    private String accessToken;
    
    @JsonProperty("refresh_token")
    private String refreshToken;
    
    @JsonProperty("token_type")
    @Builder.Default
    private String tokenType = "Bearer";
    
    @JsonProperty("expires_in")
    private Long expiresIn;
    
    @JsonProperty("user_info")
    private UserInfoDto userInfo;
    
    public AuthenticationResponse(String accessToken, Long expiresIn, UserInfoDto userInfo) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.userInfo = userInfo;
        this.tokenType = "Bearer";
    }
    
    public AuthenticationResponse(String accessToken, String refreshToken, Long expiresIn, UserInfoDto userInfo) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.userInfo = userInfo;
        this.tokenType = "Bearer";
    }
}

