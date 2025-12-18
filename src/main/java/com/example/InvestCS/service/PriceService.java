package com.example.InvestCS.service;

import com.example.InvestCS.entity.PriceHistory;
import com.example.InvestCS.entity.Skin;
import com.example.InvestCS.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PriceService {
    
    private final PriceHistoryRepository priceHistoryRepository;
    private final SteamApiService steamApiService;
    
    
    public static final String SOURCE_STEAM_MARKET = "STEAM_MARKET";
    public static final String SOURCE_MANUAL = "MANUAL";
    public static final String SOURCE_CUSTOM = "CUSTOM";
    
    
    private static final int PRIORITY_CUSTOM = 1;
    private static final int PRIORITY_MANUAL = 2;
    private static final int PRIORITY_STEAM_MARKET = 3;
    
    
    @Transactional(readOnly = true)
    public Optional<BigDecimal> getBestPrice(Skin skin) {
        log.debug("Getting best price for skin: {}", skin.getName());
        
        
        Optional<PriceHistory> customPrice = getLatestPriceBySource(skin, SOURCE_CUSTOM);
        if (customPrice.isPresent()) {
            log.debug("Using custom price for {}: {}", skin.getName(), customPrice.get().getPrice());
            return Optional.of(customPrice.get().getPrice());
        }
        
        
        Optional<PriceHistory> manualPrice = getLatestPriceBySource(skin, SOURCE_MANUAL);
        if (manualPrice.isPresent()) {
            log.debug("Using manual price for {}: {}", skin.getName(), manualPrice.get().getPrice());
            return Optional.of(manualPrice.get().getPrice());
        }
        
        
        Optional<PriceHistory> marketPrice = getLatestPriceBySource(skin, SOURCE_STEAM_MARKET);
        if (marketPrice.isPresent()) {
            log.debug("Using Steam Market price for {}: {}", skin.getName(), marketPrice.get().getPrice());
            return Optional.of(marketPrice.get().getPrice());
        }
        
        log.debug("No price available for skin: {}", skin.getName());
        return Optional.empty();
    }
    
    
    @Transactional(readOnly = true)
    public Optional<PriceHistory> getLatestPriceBySource(Skin skin, String source) {
        log.debug("Getting latest {} price for skin: {}", source, skin.getName());
        return priceHistoryRepository.findLatestBySkinAndSource(skin, source);
    }
    
    
    @Transactional(readOnly = true)
    public Optional<PriceHistory> getLatestPrice(Skin skin) {
        log.debug("Getting latest price for skin: {}", skin.getName());
        return priceHistoryRepository.findLatestBySkin(skin);
    }
    
    
    public PriceHistory updatePrice(Skin skin, BigDecimal price, String source) {
        log.info("Updating {} price for skin {}: {}", source, skin.getName(), price);
        
        validatePrice(price);
        validateSource(source);
        
        PriceHistory priceRecord = PriceHistory.builder()
                .skin(skin)
                .price(price)
                .source(source)
                .recordedAt(LocalDateTime.now())
                .build();
        
        PriceHistory saved = priceHistoryRepository.save(priceRecord);
        
        
        evictPriceCache(skin);
        
        return saved;
    }
    
    
    public PriceHistory setCustomPrice(Skin skin, BigDecimal price) {
        log.info("Setting custom price for skin {}: {}", skin.getName(), price);
        return updatePrice(skin, price, SOURCE_CUSTOM);
    }
    
    
    public PriceHistory setManualPrice(Skin skin, BigDecimal price) {
        log.info("Setting manual price for skin {}: {}", skin.getName(), price);
        return updatePrice(skin, price, SOURCE_MANUAL);
    }
    
    
    @Async
    public CompletableFuture<Optional<PriceHistory>> updateSteamMarketPrice(Skin skin) {
        log.info("Updating Steam Market price for skin: {}", skin.getName());
        
        try {
            BigDecimal marketPrice = steamApiService.getMarketPrice(skin.getMarketHashName());
            
            if (marketPrice != null) {
                PriceHistory priceRecord = updatePrice(skin, marketPrice, SOURCE_STEAM_MARKET);
                return CompletableFuture.completedFuture(Optional.of(priceRecord));
            } else {
                log.warn("No Steam Market price available for skin: {}", skin.getName());
                return CompletableFuture.completedFuture(Optional.empty());
            }
        } catch (Exception e) {
            log.error("Error updating Steam Market price for skin: " + skin.getName(), e);
            return CompletableFuture.completedFuture(Optional.empty());
        }
    }
    
    
    @Transactional(readOnly = true)
    public Page<PriceHistory> getPriceHistory(Skin skin, Pageable pageable) {
        log.debug("Getting price history for skin: {}", skin.getName());
        return priceHistoryRepository.findBySkin(skin, pageable);
    }
    
    
    @Transactional(readOnly = true)
    public List<PriceHistory> getPriceHistoryBySource(Skin skin, String source) {
        log.debug("Getting {} price history for skin: {}", source, skin.getName());
        return priceHistoryRepository.findBySkin(skin).stream()
                .filter(price -> source.equals(price.getSource()))
                .toList();
    }
    
    
    @Transactional(readOnly = true)
    public List<PriceHistory> getRecentPriceChanges(Skin skin) {
        log.debug("Getting recent price changes for skin: {}", skin.getName());
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        return priceHistoryRepository.findRecentPriceChanges(skin, cutoffTime);
    }
    
    
    @Transactional(readOnly = true)
    public List<PriceHistory> getRecentPriceChanges(Skin skin, int hours) {
        log.debug("Getting price changes for skin {} in last {} hours", skin.getName(), hours);
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);
        return priceHistoryRepository.findRecentPriceChanges(skin, cutoffTime);
    }
    
    
    @Cacheable(value = "averagePrices", key = "#skin.id")
    @Transactional(readOnly = true)
    public Optional<BigDecimal> getAveragePrice(Skin skin) {
        log.debug("Calculating average price for skin: {}", skin.getName());
        BigDecimal average = priceHistoryRepository.calculateAveragePrice(skin.getId());
        return Optional.ofNullable(average);
    }
    
    
    @Cacheable(value = "averagePricesBySource", key = "#skin.id + '_' + #source")
    @Transactional(readOnly = true)
    public Optional<BigDecimal> getAveragePriceBySource(Skin skin, String source) {
        log.debug("Calculating average {} price for skin: {}", source, skin.getName());
        BigDecimal average = priceHistoryRepository.calculateAveragePriceBySource(skin.getId(), source);
        return Optional.ofNullable(average);
    }
    
    
    @Transactional(readOnly = true)
    public Optional<PriceHistory> getHighestPrice(Skin skin) {
        log.debug("Getting highest price for skin: {}", skin.getName());
        return priceHistoryRepository.findHighestPriceBySkin(skin);
    }
    
    
    @Transactional(readOnly = true)
    public Optional<PriceHistory> getLowestPrice(Skin skin) {
        log.debug("Getting lowest price for skin: {}", skin.getName());
        return priceHistoryRepository.findLowestPriceBySkin(skin);
    }
    
    
    @Transactional(readOnly = true)
    public boolean hasPriceHistory(Skin skin) {
        return priceHistoryRepository.countBySkin(skin) > 0;
    }
    
    
    @Transactional(readOnly = true)
    public PriceStats getPriceStats(Skin skin) {
        log.debug("Getting price statistics for skin: {}", skin.getName());
        
        Optional<BigDecimal> averagePrice = getAveragePrice(skin);
        Optional<PriceHistory> highestPrice = getHighestPrice(skin);
        Optional<PriceHistory> lowestPrice = getLowestPrice(skin);
        Optional<PriceHistory> latestPrice = getLatestPrice(skin);
        long recordCount = priceHistoryRepository.countBySkin(skin);
        
        return new PriceStats(
                averagePrice.orElse(null),
                highestPrice.map(PriceHistory::getPrice).orElse(null),
                lowestPrice.map(PriceHistory::getPrice).orElse(null),
                latestPrice.map(PriceHistory::getPrice).orElse(null),
                recordCount
        );
    }
    
    
    public void cleanupOldPriceRecords(int daysToKeep) {
        log.info("Cleaning up price records older than {} days", daysToKeep);
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        priceHistoryRepository.deleteByRecordedAtBefore(cutoffDate);
    }
    
    
    @Cacheable(value = "priceSources")
    @Transactional(readOnly = true)
    public List<String> getAllPriceSources() {
        log.debug("Getting all price sources");
        return priceHistoryRepository.findDistinctSources();
    }
    
    
    private void validatePrice(BigDecimal price) {
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (price.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new IllegalArgumentException("Price is too large");
        }
    }
    
    
    private void validateSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Price source cannot be null or empty");
        }
        
        List<String> validSources = List.of(SOURCE_STEAM_MARKET, SOURCE_MANUAL, SOURCE_CUSTOM);
        if (!validSources.contains(source)) {
            log.warn("Unknown price source: {}", source);
        }
    }
    
    
    private int getSourcePriority(String source) {
        return switch (source) {
            case SOURCE_CUSTOM -> PRIORITY_CUSTOM;
            case SOURCE_MANUAL -> PRIORITY_MANUAL;
            case SOURCE_STEAM_MARKET -> PRIORITY_STEAM_MARKET;
            default -> Integer.MAX_VALUE; 
        };
    }
    
    
    @CacheEvict(value = {"averagePrices", "averagePricesBySource"}, key = "#skin.id")
    private void evictPriceCache(Skin skin) {
        log.debug("Evicting price cache for skin: {}", skin.getName());
    }
    
    
    @CacheEvict(value = "marketPrices", key = "#marketHashName")
    public void evictMarketPriceCache(String marketHashName) {
        log.debug("Evicting market price cache for: {}", marketHashName);
    }
    
    
    @CacheEvict(value = "marketPrices", allEntries = true)
    public void evictAllMarketPriceCache() {
        log.info("Evicting all market price cache entries");
    }
    
    
    @CacheEvict(value = {"marketPrices", "averagePrices", "averagePricesBySource", "priceSources"}, allEntries = true)
    public void evictAllPriceCache() {
        log.info("Evicting all price-related cache entries");
    }
    
    
    public void warmUpPriceCache(List<String> popularItems) {
        log.info("Warming up price cache for {} popular items", popularItems.size());
        
        for (String marketHashName : popularItems) {
            try {
                
                steamApiService.getMarketPrice(marketHashName);
                
                
                Thread.sleep(100);
            } catch (Exception e) {
                log.warn("Failed to warm up cache for item: {}", marketHashName, e);
            }
        }
        
        log.info("Price cache warm-up completed");
    }
    
    
    public record PriceStats(
            BigDecimal averagePrice,
            BigDecimal highestPrice,
            BigDecimal lowestPrice,
            BigDecimal latestPrice,
            long recordCount
    ) {}
}

