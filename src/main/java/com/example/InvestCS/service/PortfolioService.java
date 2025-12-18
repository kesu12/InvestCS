package com.example.InvestCS.service;

import com.example.InvestCS.entity.*;
import com.example.InvestCS.repository.PortfolioItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PortfolioService {
    
    private final PortfolioItemRepository portfolioItemRepository;
    
    
    @Transactional(readOnly = true)
    public Page<PortfolioItem> getUserPortfolio(User user, Pageable pageable) {
        log.debug("Getting portfolio for user: {}", user.getSteamId());
        return portfolioItemRepository.findByUser(user, pageable);
    }
    
    
    @Transactional(readOnly = true)
    public List<PortfolioItem> getUserPortfolioItems(User user) {
        log.debug("Getting all portfolio items for user: {}", user.getSteamId());
        return portfolioItemRepository.findByUser(user);
    }
    
    
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalPortfolioValue(User user) {
        log.debug("Calculating total portfolio value for user: {}", user.getSteamId());
        
        List<PortfolioItem> items = portfolioItemRepository.findByUser(user);
        return items.stream()
                .map(this::calculateItemTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    
    @Transactional(readOnly = true)
    public BigDecimal calculateItemTotalValue(PortfolioItem item) {
        BigDecimal totalValue = item.getTotalValue();
        log.debug("Item {} total value: {}", item.getSkin().getName(), totalValue);
        return totalValue;
    }
    
    
    public PortfolioItem addPortfolioItem(User user, Skin skin, Integer quantity) {
        log.info("Adding portfolio item for user {}: {} x{}", user.getSteamId(), skin.getName(), quantity);
        
        
        Optional<PortfolioItem> existing = portfolioItemRepository.findByUserAndSkin(user, skin);
        if (existing.isPresent()) {
            
            PortfolioItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.setUpdatedAt(LocalDateTime.now());
            return portfolioItemRepository.save(item);
        }
        
        
        PortfolioItem newItem = PortfolioItem.builder()
                .user(user)
                .skin(skin)
                .quantity(quantity)
                .useMarketPrice(true)
                .souvenir(false)
                .addedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return portfolioItemRepository.save(newItem);
    }
    
    
    public PortfolioItem addPortfolioItem(User user, Skin skin, Integer quantity, 
                                        BigDecimal floatValue, Integer patternIndex, 
                                        BigDecimal customPrice, Boolean useMarketPrice) {
        log.info("Adding detailed portfolio item for user {}: {}", user.getSteamId(), skin.getName());
        
        PortfolioItem item = PortfolioItem.builder()
                .user(user)
                .skin(skin)
                .quantity(quantity)
                .floatValue(floatValue)
                .patternIndex(patternIndex)
                .customPrice(customPrice)
                .useMarketPrice(useMarketPrice != null ? useMarketPrice : true)
                .souvenir(false)
                .addedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return portfolioItemRepository.save(item);
    }
    
    
    public PortfolioItem updateQuantity(Long itemId, Integer newQuantity) {
        log.info("Updating quantity for portfolio item {}: {}", itemId, newQuantity);
        
        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio item not found: " + itemId));
        
        item.setQuantity(newQuantity);
        item.setUpdatedAt(LocalDateTime.now());
        
        return portfolioItemRepository.save(item);
    }
    
    
    public PortfolioItem updatePrice(Long itemId, BigDecimal customPrice, Boolean useMarketPrice) {
        log.info("Updating price for portfolio item {}: custom={}, useMarket={}", 
                itemId, customPrice, useMarketPrice);
        
        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio item not found: " + itemId));
        
        item.setCustomPrice(customPrice);
        item.setUseMarketPrice(useMarketPrice);
        item.setUpdatedAt(LocalDateTime.now());
        
        return portfolioItemRepository.save(item);
    }
    
    
    public PortfolioItem updateItemProperties(Long itemId, BigDecimal floatValue, 
                                            Integer patternIndex, Integer paintSeed, 
                                            Integer stattrakKills, Boolean souvenir) {
        log.info("Updating properties for portfolio item {}", itemId);
        
        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio item not found: " + itemId));
        
        
        if (item.getSkin().canHaveFloat()) {
            item.setFloatValue(floatValue);
        }
        if (item.getSkin().canHavePattern()) {
            item.setPatternIndex(patternIndex);
            item.setPaintSeed(paintSeed);
        }
        
        item.setStattrakKills(stattrakKills);
        item.setSouvenir(souvenir);
        item.setUpdatedAt(LocalDateTime.now());
        
        return portfolioItemRepository.save(item);
    }
    
    
    public void removePortfolioItem(Long itemId) {
        log.info("Removing portfolio item {}", itemId);
        
        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio item not found: " + itemId));
        
        portfolioItemRepository.delete(item);
    }
    

    
    
    @Transactional(readOnly = true)
    public PortfolioStats getPortfolioStats(User user) {
        log.debug("Getting portfolio statistics for user: {}", user.getSteamId());
        
        List<PortfolioItem> items = portfolioItemRepository.findByUser(user);
        
        long totalItems = items.size();
        long totalQuantity = items.stream().mapToLong(PortfolioItem::getQuantity).sum();
        BigDecimal totalValue = calculateTotalPortfolioValue(user);
        
        return new PortfolioStats(totalItems, totalQuantity, totalValue);
    }
    
    
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalPortfolioValueOptimized(User user) {
        log.debug("Calculating optimized total portfolio value for user: {}", user.getSteamId());
        
        
        return portfolioItemRepository.calculateTotalPortfolioValue(user.getId());
    }
    
    
    @Transactional(readOnly = true)
    public Page<PortfolioItem> getFilteredPortfolio(User user, PortfolioFilter filter, Pageable pageable) {
        log.debug("Getting filtered portfolio for user: {} with filter: {}", user.getSteamId(), filter);
        
        if (filter.hasCustomPricesOnly()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserWithCustomPrices(user);
            return new PageImpl<>(items, pageable, items.size());
        }
        
        if (filter.hasMarketPricesOnly()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserUsingMarketPrices(user);
            return new PageImpl<>(items, pageable, items.size());
        }
        
        if (filter.hasFloatValuesOnly()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserWithFloatValues(user);
            return new PageImpl<>(items, pageable, items.size());
        }
        
        if (filter.hasStatTrakOnly()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserWithStatTrak(user);
            return new PageImpl<>(items, pageable, items.size());
        }
        
        if (filter.hasSouvenirOnly()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserAndSouvenirTrue(user);
            return new PageImpl<>(items, pageable, items.size());
        }
        

        
        if (filter.hasMinValue()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserWithValueAbove(user, filter.getMinValue());
            return new PageImpl<>(items, pageable, items.size());
        }
        
        if (filter.hasSkinNameFilter()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserAndSkinNameContaining(user, filter.getSkinName());
            return new PageImpl<>(items, pageable, items.size());
        }
        
        if (filter.hasDateFilter()) {
            List<PortfolioItem> items = portfolioItemRepository.findByUserAndAddedAtAfter(user, filter.getAddedAfter());
            return new PageImpl<>(items, pageable, items.size());
        }
        
        
        return portfolioItemRepository.findByUser(user, pageable);
    }
    
    
    @Transactional(readOnly = true)
    public PortfolioStatsOptimized getPortfolioStatsOptimized(User user) {
        log.debug("Getting optimized portfolio statistics for user: {}", user.getSteamId());
        
        
        long totalItems = portfolioItemRepository.countByUserId(user.getId());
        BigDecimal totalValue = calculateTotalPortfolioValueOptimized(user);
        
        
        long customPriceItems = portfolioItemRepository.findByUserWithCustomPrices(user).size();
        long marketPriceItems = portfolioItemRepository.findByUserUsingMarketPrices(user).size();
        long floatItems = portfolioItemRepository.findByUserWithFloatValues(user).size();
        long statTrakItems = portfolioItemRepository.findByUserWithStatTrak(user).size();
        long souvenirItems = portfolioItemRepository.findByUserAndSouvenirTrue(user).size();
        
        return new PortfolioStatsOptimized(
                totalItems, totalValue, customPriceItems, marketPriceItems,
                floatItems, statTrakItems, souvenirItems
        );
    }
    
    
    public static class PortfolioFilter {
        private boolean customPricesOnly = false;
        private boolean marketPricesOnly = false;
        private boolean floatValuesOnly = false;
        private boolean statTrakOnly = false;
        private boolean souvenirOnly = false;

        private BigDecimal minValue;
        private String skinName;
        private LocalDateTime addedAfter;
        
        
        public boolean hasCustomPricesOnly() { return customPricesOnly; }
        public void setCustomPricesOnly(boolean customPricesOnly) { this.customPricesOnly = customPricesOnly; }
        
        public boolean hasMarketPricesOnly() { return marketPricesOnly; }
        public void setMarketPricesOnly(boolean marketPricesOnly) { this.marketPricesOnly = marketPricesOnly; }
        
        public boolean hasFloatValuesOnly() { return floatValuesOnly; }
        public void setFloatValuesOnly(boolean floatValuesOnly) { this.floatValuesOnly = floatValuesOnly; }
        
        public boolean hasStatTrakOnly() { return statTrakOnly; }
        public void setStatTrakOnly(boolean statTrakOnly) { this.statTrakOnly = statTrakOnly; }
        
        public boolean hasSouvenirOnly() { return souvenirOnly; }
        public void setSouvenirOnly(boolean souvenirOnly) { this.souvenirOnly = souvenirOnly; }
        

        
        public boolean hasMinValue() { return minValue != null; }
        public BigDecimal getMinValue() { return minValue; }
        public void setMinValue(BigDecimal minValue) { this.minValue = minValue; }
        
        public boolean hasSkinNameFilter() { return skinName != null && !skinName.trim().isEmpty(); }
        public String getSkinName() { return skinName; }
        public void setSkinName(String skinName) { this.skinName = skinName; }
        
        public boolean hasDateFilter() { return addedAfter != null; }
        public LocalDateTime getAddedAfter() { return addedAfter; }
        public void setAddedAfter(LocalDateTime addedAfter) { this.addedAfter = addedAfter; }
        
        @Override
        public String toString() {
            return String.format("PortfolioFilter{customPrices=%s, marketPrices=%s, float=%s, statTrak=%s, " +
                    "souvenir=%s, minValue=%s, skinName='%s', addedAfter=%s}",
                    customPricesOnly, marketPricesOnly, floatValuesOnly, statTrakOnly,
                    souvenirOnly, minValue, skinName, addedAfter);
        }
    }
    
    
    public record PortfolioStats(
            long totalItems,
            long totalQuantity,
            BigDecimal totalValue
    ) {}
    
    
    public record PortfolioStatsOptimized(
            long totalItems,
            BigDecimal totalValue,
            long customPriceItems,
            long marketPriceItems,
            long floatItems,
            long statTrakItems,
            long souvenirItems
    ) {}
}

