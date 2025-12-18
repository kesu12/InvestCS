package com.example.InvestCS.service;

import com.example.InvestCS.entity.*;
import com.example.InvestCS.repository.PortfolioItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PortfolioServiceUnitTest {

    @Mock
    private PortfolioItemRepository portfolioItemRepository;

    @InjectMocks
    private PortfolioService portfolioService;

    private User testUser;
    private Skin weaponSkin;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setSteamId("76561198123456789");
        testUser.setUsername("TestUser");
        testUser.setCreatedAt(LocalDateTime.now());

        weaponSkin = new Skin();
        weaponSkin.setId(1L);
        weaponSkin.setName("AK-47 | Redline (Field-Tested)");
        weaponSkin.setItemType(ItemType.WEAPON);
        weaponSkin.setHasFloat(true);
        weaponSkin.setHasPattern(false);
        weaponSkin.setHasWear(true);
    }

    @Test
    void testGetUserPortfolioItems_EmptyPortfolio() {
        when(portfolioItemRepository.findByUser(testUser)).thenReturn(Collections.emptyList());

        List<PortfolioItem> items = portfolioService.getUserPortfolioItems(testUser);
        assertThat(items).isEmpty();
        verify(portfolioItemRepository).findByUser(testUser);
    }

    @Test
    void testCalculateTotalPortfolioValue_EmptyPortfolio() {
        when(portfolioItemRepository.findByUser(testUser)).thenReturn(Collections.emptyList());

        BigDecimal totalValue = portfolioService.calculateTotalPortfolioValue(testUser);
        assertThat(totalValue).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void testCalculateItemTotalValue_WithCustomPrice() {
        PortfolioItem item = createPortfolioItem();
        item.setCustomPrice(new BigDecimal("25.00"));
        item.setUseMarketPrice(false);
        item.setQuantity(2);

        BigDecimal totalValue = portfolioService.calculateItemTotalValue(item);

        assertThat(totalValue).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    void testCalculateItemTotalValue_WithMarketPrice() {
        PortfolioItem item = createPortfolioItem();
        item.setMarketPrice(new BigDecimal("30.00"));
        item.setUseMarketPrice(true);
        item.setQuantity(1);

        BigDecimal totalValue = portfolioService.calculateItemTotalValue(item);

        assertThat(totalValue).isEqualByComparingTo(new BigDecimal("30.00"));
    }

    @Test
    void testCalculateItemTotalValue_WithNullPrices() {
        PortfolioItem item = createPortfolioItem();
        item.setCustomPrice(null);
        item.setMarketPrice(null);
        item.setUseMarketPrice(true);
        item.setQuantity(1);

        BigDecimal totalValue = portfolioService.calculateItemTotalValue(item);

        assertThat(totalValue).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void testAddPortfolioItem_NewItem() {
        when(portfolioItemRepository.findByUserAndSkin(testUser, weaponSkin))
                .thenReturn(Optional.empty());
        
        PortfolioItem savedItem = createPortfolioItem();
        when(portfolioItemRepository.save(any(PortfolioItem.class))).thenReturn(savedItem);

        PortfolioItem result = portfolioService.addPortfolioItem(testUser, weaponSkin, 1);

        assertThat(result).isNotNull();
        verify(portfolioItemRepository).findByUserAndSkin(testUser, weaponSkin);
        verify(portfolioItemRepository).save(any(PortfolioItem.class));
    }

    @Test
    void testAddPortfolioItem_ExistingItem() {
        PortfolioItem existingItem = createPortfolioItem();
        existingItem.setQuantity(2);
        
        when(portfolioItemRepository.findByUserAndSkin(testUser, weaponSkin))
                .thenReturn(Optional.of(existingItem));
        when(portfolioItemRepository.save(existingItem)).thenReturn(existingItem);

        PortfolioItem result = portfolioService.addPortfolioItem(testUser, weaponSkin, 3);

        assertThat(result.getQuantity()).isEqualTo(5);
        verify(portfolioItemRepository).save(existingItem);
    }

    @Test
    void testAddPortfolioItem_WithProperties() {
        when(portfolioItemRepository.save(any(PortfolioItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BigDecimal floatValue = new BigDecimal("0.25");
        BigDecimal customPrice = new BigDecimal("30.00");

        PortfolioItem result = portfolioService.addPortfolioItem(
                testUser, weaponSkin, 1, floatValue, null, customPrice, false);

        assertThat(result.getFloatValue()).isEqualByComparingTo(floatValue);
        assertThat(result.getCustomPrice()).isEqualByComparingTo(customPrice);
        assertThat(result.getUseMarketPrice()).isFalse();
        verify(portfolioItemRepository).save(any(PortfolioItem.class));
    }

    @Test
    void testCalculateItemTotalValue_LargeNumbers() {
        PortfolioItem item = createPortfolioItem();
        item.setCustomPrice(new BigDecimal("999999.99"));
        item.setUseMarketPrice(false);
        item.setQuantity(1000000);

        BigDecimal totalValue = portfolioService.calculateItemTotalValue(item);

        assertThat(totalValue).isEqualByComparingTo(new BigDecimal("999999990000.00"));
    }

    @Test
    void testCalculateItemTotalValue_ZeroQuantity() {
        PortfolioItem item = createPortfolioItem();
        item.setCustomPrice(new BigDecimal("25.00"));
        item.setUseMarketPrice(false);
        item.setQuantity(0);

        BigDecimal totalValue = portfolioService.calculateItemTotalValue(item);

        assertThat(totalValue).isEqualByComparingTo(BigDecimal.ZERO);
    }

    private PortfolioItem createPortfolioItem() {
        PortfolioItem item = new PortfolioItem();
        item.setId(1L);
        item.setUser(testUser);
        item.setSkin(weaponSkin);
        item.setQuantity(1);
        item.setUseMarketPrice(true);
        item.setAddedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        return item;
    }
}

