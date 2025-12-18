package com.example.InvestCS.util;

import com.example.InvestCS.dto.*;
import com.example.InvestCS.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


@Component
public class PortfolioMapper {
    
    public PortfolioItemDto toDto(PortfolioItem item) {
        if (item == null) {
            return null;
        }
        
        return PortfolioItemDto.builder()
                .id(item.getId())
                .skin(toDto(item.getSkin()))
                .quantity(item.getQuantity())
                .customPrice(item.getCustomPrice())
                .marketPrice(item.getMarketPrice())
                .useMarketPrice(item.getUseMarketPrice())
                .effectivePrice(item.getEffectivePrice())
                .totalValue(item.getTotalValue())
                .floatValue(item.getFloatValue())
                .patternIndex(item.getPatternIndex())
                .paintSeed(item.getPaintSeed())
                .stattrakKills(item.getStattrakKills())
                .souvenir(item.getSouvenir())

                .addedAt(item.getAddedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
    
    public List<PortfolioItemDto> toDto(List<PortfolioItem> items) {
        if (items == null) {
            return null;
        }
        
        return items.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    public SkinDto toDto(Skin skin) {
        if (skin == null) {
            return null;
        }
        
        return SkinDto.builder()
                .id(skin.getId())
                .name(skin.getName())
                .itemType(skin.getItemType().name())
                .weaponType(skin.getWeaponType())
                .skinName(skin.getSkinName())
                .rarity(skin.getRarity())
                .exterior(skin.getExterior())
                .imageUrl(skin.getImageUrl())
                .marketHashName(skin.getMarketHashName())
                .hasFloat(skin.getHasFloat())
                .hasPattern(skin.getHasPattern())
                .hasWear(skin.getHasWear())

                .build();
    }
    

    
    public PortfolioStatsDto toDto(com.example.InvestCS.service.PortfolioService.PortfolioStats stats) {
        if (stats == null) {
            return null;
        }
        
        return PortfolioStatsDto.builder()
                .totalItems(stats.totalItems())
                .totalQuantity(stats.totalQuantity())
                .totalValue(stats.totalValue())

                .build();
    }
}

