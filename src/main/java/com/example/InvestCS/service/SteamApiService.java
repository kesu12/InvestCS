package com.example.InvestCS.service;

import com.example.InvestCS.config.SteamConfig;
import com.example.InvestCS.dto.*;
import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.exception.SteamAuthenticationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Service
public class SteamApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(SteamApiService.class);
    private static final String CS2_APP_ID = "730";
    private static final String INVENTORY_CONTEXT_ID = "2";
    
    private static final long RATE_LIMIT_DELAY_MS = 1000;
    private long lastApiCall = 0;
    
    private static final Pattern FLOAT_PATTERN = Pattern.compile("Float Value: ([0-9.]+)");
    private static final Pattern PATTERN_PATTERN = Pattern.compile("Pattern: (\\d+)");
    
    private final SteamConfig steamConfig;
    private final WebClient webClient;
    
    @Autowired
    public SteamApiService(SteamConfig steamConfig, WebClient webClient) {
        this.steamConfig = steamConfig;
        this.webClient = webClient;
    }
    
    
    @Cacheable(value = "userInventory", key = "#steamId")
    public List<SteamItemDto> getUserInventory(String steamId) {
        try {
            enforceRateLimit();
            
            String url = "https://steamcommunity.com/inventory/" + steamId + "/" + CS2_APP_ID + "/" + INVENTORY_CONTEXT_ID + "?l=english&count=5000";
            
            logger.info("Fetching inventory for Steam ID: {}", steamId);
            
            SteamInventoryDto response = webClient.get()
                    .uri(url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .header("Referer", "https://steamcommunity.com/")
                    .retrieve()
                    .bodyToMono(SteamInventoryDto.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();
            
            if (response == null) {
                logger.warn("Empty inventory response for Steam ID: {}", steamId);
                return new ArrayList<>();
            }
            
            List<SteamItemDto> items = processInventoryResponse(response);
            logger.info("Successfully processed {} CS2 items from inventory", items.size());
            return items;
            
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 403) {
                logger.warn("Steam inventory is private for Steam ID: {}", steamId);
                throw new SteamAuthenticationException("Steam inventory is private. Please make your inventory public to import items.");
            } else if (e.getStatusCode().value() == 400) {
                logger.warn("Bad request for Steam inventory, Steam ID: {} - {}", steamId, e.getResponseBodyAsString());
                throw new SteamAuthenticationException("Invalid Steam ID or inventory not accessible. Please check your Steam profile settings.");
            } else if (e.getStatusCode().value() == 500) {
                logger.warn("Steam inventory service error for Steam ID: {}", steamId);
                throw new SteamAuthenticationException("Steam inventory service is temporarily unavailable. Please try again later.");
            }
            logger.error("Steam inventory API error: {} - {} - Response: {}", e.getStatusCode(), steamId, e.getResponseBodyAsString());
            throw new SteamAuthenticationException("Steam inventory API request failed: " + e.getStatusCode() + " - " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error fetching user inventory for Steam ID: {}", steamId, e);
            throw new SteamAuthenticationException("Failed to fetch user inventory: " + e.getMessage(), e);
        }
    }
    
    
    @Cacheable(value = "marketPrices", key = "#marketHashName")
    public BigDecimal getMarketPrice(String marketHashName) {
        try {
            enforceRateLimit();
            
            String encodedName = URLEncoder.encode(marketHashName, StandardCharsets.UTF_8);
            String url = "https://steamcommunity.com/market/priceoverview/" +
                    "?appid=" + CS2_APP_ID +
                    "&currency=1" + 
                    "&market_hash_name=" + encodedName;
            
            logger.debug("Fetching market price for: {}", marketHashName);
            
            SteamMarketPriceDto response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(SteamMarketPriceDto.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            
            if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
                logger.warn("No market price available for: {}", marketHashName);
                return null;
            }
            
            BigDecimal price = parsePrice(response.getLowestPrice());
            if (price != null) {
                logger.debug("Market price for {}: ${}", marketHashName, price);
            }
            return price;
            
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 429) {
                logger.warn("Rate limited by Steam Market API for: {}", marketHashName);
                
                return null;
            }
            logger.error("Steam market API error for {}: {} - {}", 
                    marketHashName, e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            logger.error("Error fetching market price for: " + marketHashName, e);
            return null;
        }
    }
    
    
    private List<SteamItemDto> processInventoryResponse(SteamInventoryDto response) {
        if (response.getAssets() == null || response.getDescriptions() == null) {
            logger.debug("No assets or descriptions in inventory response");
            return new ArrayList<>();
        }
        
        Map<String, SteamInventoryDto.Description> descriptionMap = response.getDescriptions().stream()
                .collect(Collectors.toMap(
                        desc -> desc.getClassId() + "_" + desc.getInstanceId(),
                        desc -> desc,
                        (existing, replacement) -> existing 
                ));
        
        List<SteamItemDto> items = new ArrayList<>();
        
        for (SteamInventoryDto.Asset asset : response.getAssets()) {
            String key = asset.getClassId() + "_" + asset.getInstanceId();
            SteamInventoryDto.Description description = descriptionMap.get(key);
            
            if (description != null && isCS2Item(description)) {
                SteamItemDto item = convertToSteamItemDto(asset, description);
                if (item != null) {
                    items.add(item);
                }
            }
        }
        
        logger.debug("Processed {} items from inventory", items.size());
        return items;
    }
    
    
    private boolean isCS2Item(SteamInventoryDto.Description description) {
        return CS2_APP_ID.equals(description.getAppId()) &&
               description.getMarketHashName() != null &&
               !description.getMarketHashName().isEmpty() &&
               description.getMarketable() != null &&
               description.getMarketable() == 1;
    }
    
    
    private SteamItemDto convertToSteamItemDto(SteamInventoryDto.Asset asset, SteamInventoryDto.Description description) {
        try {
            SteamItemDto item = new SteamItemDto();
            
            item.setName(description.getName());
            item.setMarketHashName(description.getMarketHashName());
            item.setType(description.getType());
            item.setQuantity(Integer.parseInt(asset.getAmount()));
            item.setTradable(description.getTradable() == 1);
            item.setMarketable(description.getMarketable() == 1);
            
            
            if (description.getTags() != null) {
                extractItemPropertiesFromTags(item, description.getTags());
            }
            
            
            if (description.getItemDescriptions() != null) {
                extractItemPropertiesFromDescriptions(item, description.getItemDescriptions());
            }
            
            return item;
            
        } catch (Exception e) {
            logger.warn("Error converting item: " + description.getName(), e);
            return null;
        }
    }
    
    
    private void extractItemPropertiesFromTags(SteamItemDto item, List<SteamInventoryDto.Tag> tags) {
        for (SteamInventoryDto.Tag tag : tags) {
            switch (tag.getCategory()) {
                case "Type":
                    item.setItemType(determineItemType(tag.getLocalizedTagName()));
                    break;
                case "Rarity":
                    item.setRarity(tag.getLocalizedTagName());
                    break;
                case "Exterior":
                    item.setExterior(tag.getLocalizedTagName());
                    break;
            }
        }
    }
    
    
    private void extractItemPropertiesFromDescriptions(SteamItemDto item, List<SteamInventoryDto.ItemDescription> descriptions) {
        for (SteamInventoryDto.ItemDescription desc : descriptions) {
            if (desc.getValue() != null) {
                
                Matcher floatMatcher = FLOAT_PATTERN.matcher(desc.getValue());
                if (floatMatcher.find()) {
                    try {
                        item.setFloatValue(new BigDecimal(floatMatcher.group(1)));
                    } catch (NumberFormatException e) {
                        logger.debug("Could not parse float value: " + floatMatcher.group(1));
                    }
                }
                
                
                Matcher patternMatcher = PATTERN_PATTERN.matcher(desc.getValue());
                if (patternMatcher.find()) {
                    try {
                        item.setPatternIndex(Integer.parseInt(patternMatcher.group(1)));
                    } catch (NumberFormatException e) {
                        logger.debug("Could not parse pattern: " + patternMatcher.group(1));
                    }
                }
            }
        }
    }
    
    
    private String determineItemType(String tagName) {
        if (tagName == null) return ItemType.WEAPON.name();
        
        String lowerTag = tagName.toLowerCase();
        
        if (lowerTag.contains("knife")) return ItemType.KNIFE.name();
        if (lowerTag.contains("glove")) return ItemType.GLOVE.name();
        if (lowerTag.contains("sticker")) return ItemType.STICKER.name();
        if (lowerTag.contains("graffiti")) return ItemType.GRAFFITI.name();
        if (lowerTag.contains("case")) return ItemType.CASE.name();
        if (lowerTag.contains("key")) return ItemType.KEY.name();
        if (lowerTag.contains("music")) return ItemType.MUSIC_KIT.name();
        if (lowerTag.contains("agent")) return ItemType.AGENT.name();
        if (lowerTag.contains("patch")) return ItemType.PATCH.name();
        
        return ItemType.WEAPON.name(); 
    }
    
    
    private BigDecimal parsePrice(String priceString) {
        if (priceString == null || priceString.isEmpty()) {
            return null;
        }
        
        try {
            
            String cleanPrice = priceString.replaceAll("[^0-9.]", "");
            return new BigDecimal(cleanPrice);
        } catch (NumberFormatException e) {
            logger.warn("Could not parse price: " + priceString);
            return null;
        }
    }
    
    
    private void enforceRateLimit() {
        long currentTime = System.currentTimeMillis();
        long timeSinceLastCall = currentTime - lastApiCall;
        
        if (timeSinceLastCall < RATE_LIMIT_DELAY_MS) {
            try {
                long sleepTime = RATE_LIMIT_DELAY_MS - timeSinceLastCall;
                logger.debug("Rate limiting: sleeping for {}ms", sleepTime);
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Rate limit sleep interrupted");
            }
        }
        
        lastApiCall = System.currentTimeMillis();
    }
    
    
    @org.springframework.cache.annotation.CacheEvict(value = "userInventory", key = "#steamId")
    public void evictUserInventoryCache(String steamId) {
        logger.debug("Evicting user inventory cache for Steam ID: {}", steamId);
    }
    
    
    @org.springframework.cache.annotation.CacheEvict(value = "userInventory", allEntries = true)
    public void evictAllUserInventoryCache() {
        logger.info("Evicting all user inventory cache entries");
    }
    
    
    @org.springframework.cache.annotation.CacheEvict(value = "marketPrices", key = "#marketHashName")
    public void evictMarketPriceCache(String marketHashName) {
        logger.debug("Evicting market price cache for: {}", marketHashName);
    }
    
    
    @org.springframework.cache.annotation.CacheEvict(value = "marketPrices", allEntries = true)
    public void evictAllMarketPriceCache() {
        logger.info("Evicting all market price cache entries");
    }
}

