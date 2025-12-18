package com.example.InvestCS.integration;

import com.example.InvestCS.entity.*;
import com.example.InvestCS.repository.*;
import com.example.InvestCS.service.PortfolioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class BasicWorkflowIntegrationTest {

    @Autowired
    private PortfolioService portfolioService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkinRepository skinRepository;

    @Autowired
    private PortfolioItemRepository portfolioItemRepository;



    private User testUser;
    private Skin weaponSkin;
    private Skin agentSkin;

    @BeforeEach
    void setUp() {
        portfolioItemRepository.deleteAll();
        skinRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User();
        testUser.setSteamId("76561198123456789");
        testUser.setUsername("TestUser");
        testUser.setAvatarUrl("test-avatar.jpg");
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setLastLoginAt(LocalDateTime.now());
        testUser = userRepository.save(testUser);
        weaponSkin = new Skin();
        weaponSkin.setName("AK-47 | Redline (Field-Tested)");
        weaponSkin.setItemType(ItemType.WEAPON);
        weaponSkin.setWeaponType("AK-47");
        weaponSkin.setSkinName("Redline");
        weaponSkin.setRarity("Classified");
        weaponSkin.setExterior("Field-Tested");
        weaponSkin.setMarketHashName("AK-47 | Redline (Field-Tested)");
        weaponSkin.setHasFloat(true);
        weaponSkin.setHasPattern(false);
        weaponSkin.setHasWear(true);
        weaponSkin = skinRepository.save(weaponSkin);

        agentSkin = new Skin();
        agentSkin.setName("Agent | Phoenix");
        agentSkin.setItemType(ItemType.AGENT);
        agentSkin.setMarketHashName("Agent | Phoenix");
        agentSkin.setHasFloat(false);
        agentSkin.setHasPattern(false);
        agentSkin.setHasWear(false);
        agentSkin = skinRepository.save(agentSkin);
    }

    @Test
    void testBasicPortfolioOperations() {

        PortfolioItem weaponItem = portfolioService.addPortfolioItem(testUser, weaponSkin, 1);
        assertThat(weaponItem).isNotNull();
        assertThat(weaponItem.getUser()).isEqualTo(testUser);
        assertThat(weaponItem.getSkin()).isEqualTo(weaponSkin);
        assertThat(weaponItem.getQuantity()).isEqualTo(1);

        PortfolioItem agentItem = portfolioService.addPortfolioItem(testUser, agentSkin, 1);
        assertThat(agentItem).isNotNull();


        List<PortfolioItem> portfolioItems = portfolioService.getUserPortfolioItems(testUser);
        assertThat(portfolioItems).hasSize(2);


        BigDecimal totalValue = portfolioService.calculateTotalPortfolioValue(testUser);
        assertThat(totalValue).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    void testPortfolioItemWithProperties() {

        BigDecimal floatValue = new BigDecimal("0.25");
        BigDecimal customPrice = new BigDecimal("30.00");
        
        PortfolioItem item = portfolioService.addPortfolioItem(
            testUser, weaponSkin, 1, floatValue, null, customPrice, false
        );

        assertThat(item.getFloatValue()).isEqualByComparingTo(floatValue);
        assertThat(item.getCustomPrice()).isEqualByComparingTo(customPrice);
        assertThat(item.getUseMarketPrice()).isFalse();


        BigDecimal itemValue = portfolioService.calculateItemTotalValue(item);
        assertThat(itemValue).isEqualByComparingTo(customPrice);
    }



    @Test
    void testEmptyPortfolio() {

        List<PortfolioItem> items = portfolioService.getUserPortfolioItems(testUser);
        assertThat(items).isEmpty();

        BigDecimal totalValue = portfolioService.calculateTotalPortfolioValue(testUser);
        assertThat(totalValue).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void testDuplicateItemHandling() {

        PortfolioItem item1 = portfolioService.addPortfolioItem(testUser, weaponSkin, 1);
        PortfolioItem item2 = portfolioService.addPortfolioItem(testUser, weaponSkin, 2);


        assertThat(item1.getId()).isEqualTo(item2.getId());
        assertThat(item2.getQuantity()).isEqualTo(3);

        List<PortfolioItem> items = portfolioService.getUserPortfolioItems(testUser);
        assertThat(items).hasSize(1);
    }
}

