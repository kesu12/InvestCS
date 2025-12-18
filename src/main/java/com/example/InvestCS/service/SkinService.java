package com.example.InvestCS.service;

import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.entity.Skin;
import com.example.InvestCS.repository.SkinRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SkinService {
    
    private final SkinRepository skinRepository;
    
    
    @Cacheable(value = "skinSearch", key = "#query + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    @Transactional(readOnly = true)
    public Page<Skin> searchSkins(String query, Pageable pageable) {
        log.debug("Searching skins with query: '{}', page: {}", query, pageable.getPageNumber());
        
        if (!StringUtils.hasText(query)) {
            return skinRepository.findAll(pageable);
        }
        
        
        return skinRepository.searchByNameOrSkinName(query.trim(), pageable);
    }
    
    
    @Cacheable(value = "skinSearch", key = "#itemType + '_' + #query + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    @Transactional(readOnly = true)
    public Page<Skin> searchSkinsByType(ItemType itemType, String query, Pageable pageable) {
        log.debug("Searching skins by type {} with query: '{}'", itemType, query);
        
        if (!StringUtils.hasText(query)) {
            return skinRepository.findByItemType(itemType, pageable);
        }
        
        return skinRepository.findByItemTypeAndSearchTerm(itemType, query.trim(), pageable);
    }
    
    
    @Transactional(readOnly = true)
    public Optional<Skin> getSkinById(Long id) {
        log.debug("Getting skin by ID: {}", id);
        return skinRepository.findById(id);
    }
    
    
    @Transactional(readOnly = true)
    public Optional<Skin> getSkinByName(String name) {
        log.debug("Getting skin by name: {}", name);
        return skinRepository.findByName(name);
    }
    
    
    @Transactional(readOnly = true)
    public Optional<Skin> getSkinByMarketHashName(String marketHashName) {
        log.debug("Getting skin by market hash name: {}", marketHashName);
        return skinRepository.findByMarketHashName(marketHashName);
    }
    
    
    public Skin createOrUpdateSkin(String name, ItemType itemType, String weaponType, 
                                  String skinName, String rarity, String exterior, 
                                  String imageUrl, String marketHashName) {
        log.info("Creating/updating skin: {} ({})", name, itemType);
        
        Optional<Skin> existing = skinRepository.findByName(name);
        
        if (existing.isPresent()) {
            
            Skin skin = existing.get();
            skin.setItemType(itemType);
            skin.setWeaponType(weaponType);
            skin.setSkinName(skinName);
            skin.setRarity(rarity);
            skin.setExterior(exterior);
            skin.setImageUrl(imageUrl);
            skin.setMarketHashName(marketHashName);
            
            return skinRepository.save(skin);
        } else {
            
            Skin newSkin = new Skin();
            newSkin.setName(name);
            newSkin.setItemType(itemType);
            newSkin.setWeaponType(weaponType);
            newSkin.setSkinName(skinName);
            newSkin.setRarity(rarity);
            newSkin.setExterior(exterior);
            newSkin.setImageUrl(imageUrl);
            newSkin.setMarketHashName(marketHashName);
            newSkin.setCreatedAt(LocalDateTime.now());
            
            return skinRepository.save(newSkin);
        }
    }
    
    
    public ItemClassification classifyItem(String itemName) {
        log.debug("Classifying item: {}", itemName);
        
        String lowerName = itemName.toLowerCase();
        
        
        ItemType itemType = determineItemType(lowerName);
        
        
        String weaponType = null;
        if (itemType == ItemType.WEAPON) {
            weaponType = determineWeaponType(lowerName);
        }
        
        
        String skinName = extractSkinName(itemName);
        String exterior = extractExterior(itemName);
        String rarity = determineRarity(lowerName);
        
        return new ItemClassification(
                itemType,
                weaponType,
                skinName,
                exterior,
                rarity,
                itemType.hasFloat(),
                itemType.hasPattern(),
                itemType.hasWear(),
                itemType.canHaveStickers(),
                itemType.canHavePatches()
        );
    }
    
    
    private ItemType determineItemType(String lowerName) {
        
        if (lowerName.contains("knife") || lowerName.contains("bayonet") || 
            lowerName.contains("karambit") || lowerName.contains("butterfly") ||
            lowerName.contains("huntsman") || lowerName.contains("flip") ||
            lowerName.contains("gut") || lowerName.contains("falchion") ||
            lowerName.contains("bowie") || lowerName.contains("shadow daggers") ||
            lowerName.contains("navaja") || lowerName.contains("stiletto") ||
            lowerName.contains("ursus") || lowerName.contains("talon") ||
            lowerName.contains("skeleton") || lowerName.contains("survival") ||
            lowerName.contains("nomad") || lowerName.contains("paracord") ||
            lowerName.contains("classic")) {
            return ItemType.KNIFE;
        }
        
        
        if (lowerName.contains("gloves")) {
            return ItemType.GLOVE;
        }
        
        
        if (lowerName.contains("sticker")) {
            return ItemType.STICKER;
        }
        
        
        if (lowerName.contains("graffiti") || lowerName.contains("sealed graffiti")) {
            return ItemType.GRAFFITI;
        }
        
        
        if (lowerName.contains("case") && !lowerName.contains("key")) {
            return ItemType.CASE;
        }
        
        
        if (lowerName.contains("key")) {
            return ItemType.KEY;
        }
        
        
        if (lowerName.contains("music kit")) {
            return ItemType.MUSIC_KIT;
        }
        
        
        if (lowerName.contains("agent") || lowerName.contains("specialist") ||
            lowerName.contains("lieutenant") || lowerName.contains("commander")) {
            return ItemType.AGENT;
        }
        
        
        if (lowerName.contains("patch")) {
            return ItemType.PATCH;
        }
        
        
        return ItemType.WEAPON;
    }
    
    
    private String determineWeaponType(String lowerName) {
        
        if (lowerName.contains("ak-47")) return "AK-47";
        if (lowerName.contains("m4a4")) return "M4A4";
        if (lowerName.contains("m4a1-s")) return "M4A1-S";
        if (lowerName.contains("awp")) return "AWP";
        if (lowerName.contains("ssg 08")) return "SSG 08";
        if (lowerName.contains("scar-20")) return "SCAR-20";
        if (lowerName.contains("g3sg1")) return "G3SG1";
        if (lowerName.contains("galil ar")) return "Galil AR";
        if (lowerName.contains("famas")) return "FAMAS";
        if (lowerName.contains("aug")) return "AUG";
        if (lowerName.contains("sg 553")) return "SG 553";
        
        
        if (lowerName.contains("glock-18")) return "Glock-18";
        if (lowerName.contains("usp-s")) return "USP-S";
        if (lowerName.contains("p2000")) return "P2000";
        if (lowerName.contains("p250")) return "P250";
        if (lowerName.contains("five-seven")) return "Five-SeveN";
        if (lowerName.contains("tec-9")) return "Tec-9";
        if (lowerName.contains("cz75-auto")) return "CZ75-Auto";
        if (lowerName.contains("desert eagle")) return "Desert Eagle";
        if (lowerName.contains("dual berettas")) return "Dual Berettas";
        if (lowerName.contains("r8 revolver")) return "R8 Revolver";
        
        
        if (lowerName.contains("mac-10")) return "MAC-10";
        if (lowerName.contains("mp9")) return "MP9";
        if (lowerName.contains("mp7")) return "MP7";
        if (lowerName.contains("ump-45")) return "UMP-45";
        if (lowerName.contains("p90")) return "P90";
        if (lowerName.contains("pp-bizon")) return "PP-Bizon";
        if (lowerName.contains("mp5-sd")) return "MP5-SD";
        
        
        if (lowerName.contains("nova")) return "Nova";
        if (lowerName.contains("xm1014")) return "XM1014";
        if (lowerName.contains("sawed-off")) return "Sawed-Off";
        if (lowerName.contains("mag-7")) return "MAG-7";
        
        
        if (lowerName.contains("m249")) return "M249";
        if (lowerName.contains("negev")) return "Negev";
        
        return null;
    }
    
    
    private String extractSkinName(String itemName) {
        
        String[] parts = itemName.split("\\|");
        if (parts.length > 1) {
            String skinPart = parts[1].trim();
            
            String[] skinParts = skinPart.split("\\(");
            return skinParts[0].trim();
        }
        return null;
    }
    
    
    private String extractExterior(String itemName) {
        if (itemName.contains("Factory New")) return "Factory New";
        if (itemName.contains("Minimal Wear")) return "Minimal Wear";
        if (itemName.contains("Field-Tested")) return "Field-Tested";
        if (itemName.contains("Well-Worn")) return "Well-Worn";
        if (itemName.contains("Battle-Scarred")) return "Battle-Scarred";
        return null;
    }
    
    
    private String determineRarity(String lowerName) {
        
        
        if (lowerName.contains("dragon lore") || lowerName.contains("medusa") || 
            lowerName.contains("howl")) {
            return "Contraband";
        }
        if (lowerName.contains("knife") || lowerName.contains("gloves")) {
            return "Covert";
        }
        return "Unknown";
    }
    
    
    @Cacheable(value = "skinsByType", key = "#itemType")
    @Transactional(readOnly = true)
    public Page<Skin> getSkinsByType(ItemType itemType, Pageable pageable) {
        log.debug("Getting skins by type: {}", itemType);
        return skinRepository.findByItemType(itemType, pageable);
    }
    
    
    @Cacheable(value = "weaponTypes")
    @Transactional(readOnly = true)
    public List<String> getAllWeaponTypes() {
        log.debug("Getting all weapon types");
        return skinRepository.findDistinctWeaponTypes();
    }
    
    
    @Cacheable(value = "rarities")
    @Transactional(readOnly = true)
    public List<String> getAllRarities() {
        log.debug("Getting all rarities");
        return skinRepository.findDistinctRarities();
    }
    
    
    @Transactional(readOnly = true)
    public SkinStats getSkinStats() {
        log.debug("Getting skin statistics");
        
        long totalSkins = skinRepository.count();
        long weaponCount = skinRepository.countByItemType(ItemType.WEAPON);
        long knifeCount = skinRepository.countByItemType(ItemType.KNIFE);
        long gloveCount = skinRepository.countByItemType(ItemType.GLOVE);
        long stickerCount = skinRepository.countByItemType(ItemType.STICKER);
        
        return new SkinStats(totalSkins, weaponCount, knifeCount, gloveCount, stickerCount);
    }
    
    
    public record ItemClassification(
            ItemType itemType,
            String weaponType,
            String skinName,
            String exterior,
            String rarity,
            boolean hasFloat,
            boolean hasPattern,
            boolean hasWear,
            boolean canHaveStickers,
            boolean canHavePatches
    ) {}
    
    
    public record SkinStats(
            long totalSkins,
            long weaponCount,
            long knifeCount,
            long gloveCount,
            long stickerCount
    ) {}
}

