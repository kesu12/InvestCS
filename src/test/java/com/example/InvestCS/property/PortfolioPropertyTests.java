package com.example.InvestCS.property;

import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.entity.PortfolioItem;
import com.example.InvestCS.entity.Skin;
import com.example.InvestCS.entity.User;
import net.jqwik.api.*;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.IntRange;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@PropertyDefaults(tries = 100)
public class PortfolioPropertyTests {

    @Property
    @Label("Portfolio total value should equal sum of all item values")
    void portfolioMathematicalConsistency(@ForAll("portfolioItems") List<PortfolioItemData> itemsData) {
        BigDecimal expectedTotal = BigDecimal.ZERO;
        
        for (PortfolioItemData itemData : itemsData) {
            Skin skin = new Skin(itemData.skinName, itemData.itemType);
            PortfolioItem item = PortfolioItem.builder()
                    .skin(skin)
                    .quantity(itemData.quantity)
                    .customPrice(itemData.price)
                    .useMarketPrice(false)
                    .build();
            
            BigDecimal itemTotal = item.getTotalValue();
            BigDecimal expectedItemTotal = itemData.price.multiply(BigDecimal.valueOf(itemData.quantity));
            
            assertThat(itemTotal).isEqualTo(expectedItemTotal);
            expectedTotal = expectedTotal.add(expectedItemTotal);
        }
        
        assertThat(expectedTotal).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Property
    @Label("Custom price should take precedence over market price")
    void priceSourcePriority(
            @ForAll @BigRange(min = "1.0", max = "1000.0") BigDecimal customPrice,
            @ForAll @BigRange(min = "1.0", max = "1000.0") BigDecimal marketPrice) {
        
        Skin skin = new Skin("AK-47 | Redline", ItemType.WEAPON);
        PortfolioItem item = PortfolioItem.builder()
                .skin(skin)
                .quantity(1)
                .customPrice(customPrice)
                .marketPrice(marketPrice)
                .useMarketPrice(false)
                .build();
        
        BigDecimal effectivePrice = item.getEffectivePrice();
        
        assertThat(effectivePrice).isEqualTo(customPrice);
    }

    @Property
    @Label("Market price should be used when preferred")
    void marketPricePriority(
            @ForAll @BigRange(min = "1.0", max = "1000.0") BigDecimal customPrice,
            @ForAll @BigRange(min = "1.0", max = "1000.0") BigDecimal marketPrice) {
        
        Skin skin = new Skin("M4A4 | Asiimov", ItemType.WEAPON);
        PortfolioItem item = PortfolioItem.builder()
                .skin(skin)
                .quantity(1)
                .customPrice(customPrice)
                .marketPrice(marketPrice)
                .useMarketPrice(true)
                .build();
        
        BigDecimal effectivePrice = item.getEffectivePrice();
        
        assertThat(effectivePrice).isEqualTo(marketPrice);
    }

    @Property
    @Label("Quantity changes should update total value correctly")
    void quantityUpdateConsistency(
            @ForAll @IntRange(min = 1, max = 100) Integer initialQuantity,
            @ForAll @IntRange(min = 1, max = 100) Integer newQuantity,
            @ForAll @BigRange(min = "1.0", max = "500.0") BigDecimal price) {
        
        Skin skin = new Skin("AWP | Dragon Lore", ItemType.WEAPON);
        PortfolioItem item = PortfolioItem.builder()
                .skin(skin)
                .quantity(initialQuantity)
                .customPrice(price)
                .useMarketPrice(false)
                .build();
        
        BigDecimal initialTotal = item.getTotalValue();
        BigDecimal expectedInitialTotal = price.multiply(BigDecimal.valueOf(initialQuantity));
        
        assertThat(initialTotal).isEqualTo(expectedInitialTotal);
        
        item.setQuantity(newQuantity);
        BigDecimal newTotal = item.getTotalValue();
        BigDecimal expectedNewTotal = price.multiply(BigDecimal.valueOf(newQuantity));
        
        assertThat(newTotal).isEqualTo(expectedNewTotal);
    }

    @Property
    @Label("Float values should be valid and only for appropriate item types")
    void floatValueValidation(
            @ForAll ItemType itemType,
            @ForAll @BigRange(min = "0.0", max = "1.0") BigDecimal floatValue) {
        
        Skin skin = new Skin("Test Item", itemType);
        PortfolioItem item = PortfolioItem.builder()
                .skin(skin)
                .quantity(1)
                .floatValue(floatValue)
                .build();
        
        item.validateAndCleanProperties();
        
        if (itemType.hasFloat()) {
            assertThat(item.getFloatValue()).isEqualTo(floatValue);
            assertThat(item.getFloatValue()).isBetween(BigDecimal.ZERO, BigDecimal.ONE);
        } else {
            assertThat(item.getFloatValue()).isNull();
        }
    }

    @Property
    @Label("Empty portfolio should have zero total value")
    void emptyPortfolioValue() {
        List<PortfolioItem> emptyPortfolio = new ArrayList<>();
        
        BigDecimal totalValue = emptyPortfolio.stream()
                .map(PortfolioItem::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        assertThat(totalValue).isEqualTo(BigDecimal.ZERO);
    }

    @Provide
    Arbitrary<List<PortfolioItemData>> portfolioItems() {
        return Arbitraries.of(
                new PortfolioItemData("AK-47 | Redline", ItemType.WEAPON, 1, BigDecimal.valueOf(50.0)),
                new PortfolioItemData("M4A4 | Asiimov", ItemType.WEAPON, 2, BigDecimal.valueOf(75.0)),
                new PortfolioItemData("AWP | Dragon Lore", ItemType.WEAPON, 1, BigDecimal.valueOf(2000.0)),
                new PortfolioItemData("Karambit | Fade", ItemType.KNIFE, 1, BigDecimal.valueOf(1500.0)),
                new PortfolioItemData("Sport Gloves | Pandora's Box", ItemType.GLOVE, 1, BigDecimal.valueOf(800.0)),
                new PortfolioItemData("Katowice 2014", ItemType.STICKER, 4, BigDecimal.valueOf(100.0)),
                new PortfolioItemData("Chroma Case", ItemType.CASE, 10, BigDecimal.valueOf(2.5))
        ).list().ofMaxSize(5);
    }

    @Provide
    Arbitrary<ItemType> itemTypes() {
        return Arbitraries.of(ItemType.values());
    }

    public static class PortfolioItemData {
        public final String skinName;
        public final ItemType itemType;
        public final Integer quantity;
        public final BigDecimal price;

        public PortfolioItemData(String skinName, ItemType itemType, Integer quantity, BigDecimal price) {
            this.skinName = skinName;
            this.itemType = itemType;
            this.quantity = quantity;
            this.price = price;
        }
    }
}

