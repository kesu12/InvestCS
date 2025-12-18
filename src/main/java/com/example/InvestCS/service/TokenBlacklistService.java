package com.example.InvestCS.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;


@Service
public class TokenBlacklistService {
    
    private static final Logger logger = LoggerFactory.getLogger(TokenBlacklistService.class);
    private static final String BLACKLIST_PREFIX = "blacklisted_token:";
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    
    public void blacklistToken(String tokenId, Date expirationDate) {
        try {
            String key = BLACKLIST_PREFIX + tokenId;
            long ttlSeconds = Math.max(0, (expirationDate.getTime() - System.currentTimeMillis()) / 1000);
            
            if (ttlSeconds > 0) {
                redisTemplate.opsForValue().set(key, "blacklisted", Duration.ofSeconds(ttlSeconds));
                logger.debug("Token {} blacklisted with TTL {} seconds", tokenId, ttlSeconds);
            } else {
                logger.debug("Token {} already expired, not adding to blacklist", tokenId);
            }
        } catch (Exception e) {
            logger.error("Failed to blacklist token {}", tokenId, e);
            throw new RuntimeException("Failed to blacklist token", e);
        }
    }
    
    
    public boolean isTokenBlacklisted(String tokenId) {
        try {
            String key = BLACKLIST_PREFIX + tokenId;
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            logger.error("Failed to check blacklist status for token {}", tokenId, e);
            
            return false;
        }
    }
    
    
    public void removeFromBlacklist(String tokenId) {
        try {
            String key = BLACKLIST_PREFIX + tokenId;
            redisTemplate.delete(key);
            logger.debug("Token {} removed from blacklist", tokenId);
        } catch (Exception e) {
            logger.error("Failed to remove token {} from blacklist", tokenId, e);
        }
    }
}

