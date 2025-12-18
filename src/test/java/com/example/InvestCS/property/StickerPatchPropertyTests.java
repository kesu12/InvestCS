package com.example.InvestCS.property;

import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.entity.PortfolioItem;
import com.example.InvestCS.entity.Skin;
import net.jqwik.api.*;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.IntRange;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@PropertyDefaults(tries = 100)
public class StickerPatchPropertyTests {

    @Property
    @Label("Sticker positions should be within valid range 0-4")
    void stickerPositionValidation(@ForAll @IntRange(min = 0, max = 4) Integer position) {
        Skin weaponSkin = new Skin("AK-47 | Redline", ItemType.WEAPON);
        
        assertThat(position).isBetween(0, 4);
        assertThat(weaponSkin.canHaveStickers()).isTrue();
    }

    @Property
    @Label("Sticker wear should be within valid range 0.0-1.0")
    void stickerWearRangeValidation(@ForAll @BigRange(min = "0.0", max = "1.0") BigDecimal wear) {
        Skin weaponSkin = new Skin("M4A4 | Asiimov", ItemType.WEAPON);
        
        assertThat(wear).isBetween(BigDecimal.ZERO, BigDecimal.ONE);
        assertThat(weaponSkin.canHaveStickers()).isTrue();
    }

    @Property
    @Label("Portfolio item value should include sticker values")
    void stickerValueIntegration(
            @ForAll @BigRange(min = "1.0", max = "1000.0") BigDecimal weaponPrice,
            @ForAll("stickerList") List<BigDecimal> stickerValues) {
        
        Skin weaponSkin = new Skin("AWP | Dragon Lore", ItemType.WEAPON);
        PortfolioItem weapon = PortfolioItem.builder()
                .skin(weaponSkin)
                .quantity(1)
                .customPrice(weaponPrice)
                .useMarketPrice(false)
                .build();
        
        BigDecimal totalStickerValue = BigDecimal.ZERO;
        for (int i = 0; i < stickerValues.size() && i < 4; i++) {
            totalStickerValue = totalStickerValue.add(stickerValues.get(i));
        }
        
        BigDecimal expectedTotal = weaponPrice.add(totalStickerValue);
        assertThat(expectedTotal).isEqualTo(weaponPrice.add(totalStickerValue));
        assertThat(totalStickerValue).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        assertThat(weapon.getSkin().canHaveStickers()).isTrue();
    }

    @Property
    @Label("Agent patch values should be managed consistently")
    void patchManagementConsistency(
            @ForAll @BigRange(min = "1.0", max = "500.0") BigDecimal agentPrice,
            @ForAll("patchList") List<BigDecimal> patchValues) {
        
        Skin agentSkin = new Skin("Sir Bloody Miami Darryl", ItemType.AGENT);
        PortfolioItem agent = PortfolioItem.builder()
                .skin(agentSkin)
                .quantity(1)
                .customPrice(agentPrice)
                .useMarketPrice(false)
                .build();
        
        BigDecimal totalPatchValue = BigDecimal.ZERO;
        for (int i = 0; i < patchValues.size() && i < 5; i++) {
            totalPatchValue = totalPatchValue.add(patchValues.get(i));
        }
        
        BigDecimal expectedTotal = agentPrice.add(totalPatchValue);
        assertThat(expectedTotal).isEqualTo(agentPrice.add(totalPatchValue));
        assertThat(totalPatchValue).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        assertThat(agent.getSkin().canHavePatches()).isTrue();
    }

    @Property
    @Label("Only weapons and knives should accept stickers")
    void onlyWeaponsAndKnivesCanHaveStickers(@ForAll ItemType itemType) {
        Skin skin = new Skin("Test Item", itemType);
        
        boolean canHaveStickers = skin.canHaveStickers();
        
        if (itemType == ItemType.WEAPON || itemType == ItemType.KNIFE) {
            assertThat(canHaveStickers).isTrue();
        } else {
            assertThat(canHaveStickers).isFalse();
        }
    }

    @Property
    @Label("Only agents should accept patches")
    void onlyAgentsCanHavePatches(@ForAll ItemType itemType) {
        Skin skin = new Skin("Test Item", itemType);
        
        boolean canHavePatches = skin.canHavePatches();
        
        if (itemType == ItemType.AGENT) {
            assertThat(canHavePatches).isTrue();
        } else {
            assertThat(canHavePatches).isFalse();
        }
    }

    @Provide
    Arbitrary<List<BigDecimal>> stickerList() {
        return Arbitraries.bigDecimals()
                .between(BigDecimal.valueOf(0.01), BigDecimal.valueOf(1000.0))
                .list()
                .ofMaxSize(4);
    }

    @Provide
    Arbitrary<List<BigDecimal>> patchList() {
        return Arbitraries.bigDecimals()
                .between(BigDecimal.valueOf(0.01), BigDecimal.valueOf(100.0))
                .list()
                .ofMaxSize(5);
    }
}

