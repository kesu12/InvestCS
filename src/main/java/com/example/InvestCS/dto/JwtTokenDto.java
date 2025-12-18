package com.example.InvestCS.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"token"})
@EqualsAndHashCode
public class JwtTokenDto {
    
    private String token;
    
    @Builder.Default
    private String type = "Bearer";
    
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
    private String subject;
    
    public JwtTokenDto(String token, LocalDateTime issuedAt, LocalDateTime expiresAt, String subject) {
        this.token = token;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.subject = subject;
        this.type = "Bearer";
    }
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}

