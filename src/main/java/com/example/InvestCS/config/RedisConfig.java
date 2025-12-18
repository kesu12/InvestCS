package com.example.InvestCS.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisConfig {

    public static final String MARKET_PRICES_CACHE = "marketPrices";
    public static final String AVERAGE_PRICES_CACHE = "averagePrices";
    public static final String AVERAGE_PRICES_BY_SOURCE_CACHE = "averagePricesBySource";
    public static final String PRICE_SOURCES_CACHE = "priceSources";
    public static final String SKIN_SEARCH_CACHE = "skinSearch";
    public static final String USER_INVENTORY_CACHE = "userInventory";

    private static final Duration MARKET_PRICES_TTL = Duration.ofMinutes(15);
    private static final Duration AVERAGE_PRICES_TTL = Duration.ofHours(1);
    private static final Duration PRICE_SOURCES_TTL = Duration.ofHours(6);
    private static final Duration SKIN_SEARCH_TTL = Duration.ofMinutes(30);
    private static final Duration USER_INVENTORY_TTL = Duration.ofMinutes(10);
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }
    
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        cacheConfigurations.put(MARKET_PRICES_CACHE, defaultConfig.entryTtl(MARKET_PRICES_TTL));

        cacheConfigurations.put(AVERAGE_PRICES_CACHE, defaultConfig.entryTtl(AVERAGE_PRICES_TTL));
        cacheConfigurations.put(AVERAGE_PRICES_BY_SOURCE_CACHE, defaultConfig.entryTtl(AVERAGE_PRICES_TTL));

        cacheConfigurations.put(PRICE_SOURCES_CACHE, defaultConfig.entryTtl(PRICE_SOURCES_TTL));

        cacheConfigurations.put(SKIN_SEARCH_CACHE, defaultConfig.entryTtl(SKIN_SEARCH_TTL));

        cacheConfigurations.put(USER_INVENTORY_CACHE, defaultConfig.entryTtl(USER_INVENTORY_TTL));
        
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}

