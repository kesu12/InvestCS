package com.example.InvestCS.security;

import com.example.InvestCS.config.JwtConfig;
import com.example.InvestCS.entity.User;
import com.example.InvestCS.service.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);
    
    @Autowired
    private JwtConfig jwtConfig;
    
    @Autowired
    private TokenBlacklistService tokenBlacklistService;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes());
    }
    
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    public String extractTokenId(String token) {
        return extractClaim(token, Claims::getId);
    }
    
    public String extractUserRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }
    
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }
    
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            logger.error("Failed to parse JWT token", e);
            throw e;
        }
    }
    
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    private Boolean isTokenBlacklisted(String token) {
        try {
            String tokenId = extractTokenId(token);
            return tokenId != null && tokenBlacklistService.isTokenBlacklisted(tokenId);
        } catch (Exception e) {
            logger.error("Failed to check token blacklist status", e);
            return false;
        }
    }
    
    public String generateToken(String steamId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "USER");
        return createToken(claims, steamId);
    }
    
    public String generateTokenWithUserClaims(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        claims.put("role", "USER");
        return createToken(claims, user.getSteamId());
    }
    
    public String generateRefreshToken(String steamId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        claims.put("role", "USER");
        
        return Jwts.builder()
                .claims(claims)
                .subject(steamId)
                .id(UUID.randomUUID().toString())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + (jwtConfig.getExpiration() * 7))) 
                .signWith(getSigningKey())
                .compact();
    }
    
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .id(UUID.randomUUID().toString()) 
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtConfig.getExpiration()))
                .signWith(getSigningKey())
                .compact();
    }
    
    public Boolean validateToken(String token, String steamId) {
        try {
            final String extractedSteamId = extractUsername(token);
            return (extractedSteamId.equals(steamId) && 
                    !isTokenExpired(token) && 
                    !isTokenBlacklisted(token));
        } catch (Exception e) {
            logger.error("Token validation failed", e);
            return false;
        }
    }
    
    public Boolean validateRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String tokenType = claims.get("type", String.class);
            return "refresh".equals(tokenType) && 
                   !isTokenExpired(token) && 
                   !isTokenBlacklisted(token);
        } catch (Exception e) {
            logger.error("Refresh token validation failed", e);
            return false;
        }
    }
    
    public String refreshAccessToken(String refreshToken) {
        if (!validateRefreshToken(refreshToken)) {
            throw new JwtException("Invalid refresh token");
        }
        
        String steamId = extractUsername(refreshToken);
        return generateToken(steamId);
    }
    
    public void blacklistToken(String token) {
        try {
            String tokenId = extractTokenId(token);
            Date expiration = extractExpiration(token);
            
            if (tokenId != null && expiration != null) {
                tokenBlacklistService.blacklistToken(tokenId, expiration);
                logger.debug("Token {} successfully blacklisted", tokenId);
            }
        } catch (Exception e) {
            logger.error("Failed to blacklist token", e);
            throw new RuntimeException("Failed to blacklist token", e);
        }
    }
}

