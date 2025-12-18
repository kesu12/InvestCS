package com.example.InvestCS.property;

import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.entity.PortfolioItem;
import com.example.InvestCS.entity.Skin;
import net.jqwik.api.*;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.IntRange;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@PropertyDefaults(tries = 100)
public class ItemTypePropertyTests {

    @Property
    @Label("Item type classification should set correct capability flags")
    void itemTypeClassificationConsistency(@ForAll ItemType itemType) {
        Skin skin = new Skin("Test Item", itemType);
        
        assertThat(skin.getHasFloat()).isEqualTo(itemType.hasFloat());
        assertThat(skin.getHasPattern()).isEqualTo(itemType.hasPattern());
        assertThat(skin.getHasWear()).isEqualTo(itemType.hasWear());
        
        assertThat(skin.canHaveFloat()).isEqualTo(itemType.hasFloat());
        assertThat(skin.canHavePattern()).isEqualTo(itemType.hasPattern());
        assertThat(skin.canHaveWear()).isEqualTo(itemType.hasWear());
        assertThat(skin.canHaveStickers()).isEqualTo(itemType.canHaveStickers());
        assertThat(skin.canHavePatches()).isEqualTo(itemType.canHavePatches());
    }

    @Property
    @Label("Portfolio item properties should only be set for compatible item types")
    void itemTypePropertyValidation(
            @ForAll ItemType itemType,
            @ForAll @BigRange(min = "0.0", max = "1.0") BigDecimal floatValue,
            @ForAll @IntRange(min = 0, max = 999999) Integer patternIndex) {
        
        Skin skin = new Skin("Test Item", itemType);
        
        PortfolioItem item = PortfolioItem.builder()
                .skin(skin)
                .quantity(1)
                .floatValue(floatValue)
                .patternIndex(patternIndex)
                .build();
        
        item.validateAndCleanProperties();
        
        if (itemType.hasFloat()) {
            assertThat(item.getFloatValue()).isEqualTo(floatValue);
        } else {
            assertThat(item.getFloatValue()).isNull();
        }
        
        if (itemType.hasPattern()) {
            assertThat(item.getPatternIndex()).isEqualTo(patternIndex);
        } else {
            assertThat(item.getPatternIndex()).isNull();
        }
    }

    @Property
    @Label("Float values should be within valid range for float-capable items")
    void floatValueRangeValidation(@ForAll @BigRange(min = "0.0", max = "1.0") BigDecimal validFloat) {
        Skin weaponSkin = new Skin("AK-47 | Redline", ItemType.WEAPON);
        
        PortfolioItem item = PortfolioItem.builder()
                .skin(weaponSkin)
                .quantity(1)
                .floatValue(validFloat)
                .build();
        
        assertThat(item.getFloatValue()).isEqualTo(validFloat);
        assertThat(item.getFloatValue()).isBetween(BigDecimal.ZERO, BigDecimal.ONE);
    }

    @Property
    @Label("Non-float items should have null float values")
    void nonFloatItemsHaveNullFloat(@ForAll @BigRange(min = "0.0", max = "1.0") BigDecimal floatValue) {
        ItemType[] nonFloatTypes = {ItemType.STICKER, ItemType.GRAFFITI, ItemType.CASE, 
                                   ItemType.KEY, ItemType.MUSIC_KIT, ItemType.AGENT, ItemType.PATCH};
        
        for (ItemType itemType : nonFloatTypes) {
            Skin skin = new Skin("Test Item", itemType);
            PortfolioItem item = PortfolioItem.builder()
                    .skin(skin)
                    .quantity(1)
                    .floatValue(floatValue)
                    .build();
            
            item.validateAndCleanProperties();
            
            assertThat(item.getFloatValue()).isNull();
        }
    }

    @Property
    @Label("Non-pattern items should have null pattern values")
    void nonPatternItemsHaveNullPattern(@ForAll @IntRange(min = 0, max = 999999) Integer patternIndex) {
        ItemType[] nonPatternTypes = {ItemType.GLOVE, ItemType.STICKER, ItemType.GRAFFITI, 
                                     ItemType.CASE, ItemType.KEY, ItemType.MUSIC_KIT, ItemType.AGENT, ItemType.PATCH};
        
        for (ItemType itemType : nonPatternTypes) {
            Skin skin = new Skin("Test Item", itemType);
            PortfolioItem item = PortfolioItem.builder()
                    .skin(skin)
                    .quantity(1)
                    .patternIndex(patternIndex)
                    .build();
            
            item.validateAndCleanProperties();
            
            assertThat(item.getPatternIndex()).isNull();
        }
    }

    @Provide
    Arbitrary<ItemType> itemTypes() {
        return Arbitraries.of(ItemType.values());
    }
}

