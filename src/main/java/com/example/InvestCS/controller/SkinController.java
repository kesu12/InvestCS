package com.example.InvestCS.controller;

import com.example.InvestCS.dto.SkinDto;
import com.example.InvestCS.entity.ItemType;
import com.example.InvestCS.entity.Skin;
import com.example.InvestCS.service.SkinService;
import com.example.InvestCS.util.PortfolioMapper;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/api/skins")
@CrossOrigin(origins = "*")
@Validated
public class SkinController {
    
    private static final Logger logger = LoggerFactory.getLogger(SkinController.class);
    
    @Autowired
    private SkinService skinService;
    
    @Autowired
    private PortfolioMapper portfolioMapper;
    
    
    @GetMapping("/search")
    public ResponseEntity<?> searchSkins(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String itemType,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Skin> skinPage;
            
            if (itemType != null && !itemType.isEmpty()) {
                try {
                    ItemType type = ItemType.valueOf(itemType.toUpperCase());
                    skinPage = skinService.searchSkinsByType(type, query, pageable);
                } catch (IllegalArgumentException e) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "invalid_item_type");
                    error.put("message", "Invalid item type: " + itemType);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
                }
            } else {
                skinPage = skinService.searchSkins(query, pageable);
            }
            
            Page<SkinDto> skinDtoPage = skinPage.map(portfolioMapper::toDto);
            
            Map<String, Object> response = new HashMap<>();
            response.put("skins", skinDtoPage.getContent());
            response.put("page", skinDtoPage.getNumber());
            response.put("size", skinDtoPage.getSize());
            response.put("total_elements", skinDtoPage.getTotalElements());
            response.put("total_pages", skinDtoPage.getTotalPages());
            response.put("query", query);
            response.put("item_type", itemType);
            
            logger.info("Skin search completed: query='{}', type='{}', results={}", 
                    query, itemType, skinDtoPage.getTotalElements());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error searching skins", e);
            return createErrorResponse("Failed to search skins", e.getMessage());
        }
    }
    
    
    @GetMapping("/{skinId}")
    public ResponseEntity<?> getSkinDetails(@PathVariable Long skinId) {
        try {
            Optional<Skin> skinOpt = skinService.getSkinById(skinId);
            
            if (skinOpt.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "skin_not_found");
                error.put("message", "Skin not found with ID: " + skinId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            Skin skin = skinOpt.get();
            SkinDto skinDto = portfolioMapper.toDto(skin);
            
            logger.debug("Retrieved skin details for ID: {}", skinId);
            
            return ResponseEntity.ok(skinDto);
            
        } catch (Exception e) {
            logger.error("Error retrieving skin details for ID: " + skinId, e);
            return createErrorResponse("Failed to retrieve skin details", e.getMessage());
        }
    }
    
    
    @GetMapping("/{skinId}/properties")
    public ResponseEntity<?> getSkinProperties(@PathVariable Long skinId) {
        try {
            Optional<Skin> skinOpt = skinService.getSkinById(skinId);
            
            if (skinOpt.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "skin_not_found");
                error.put("message", "Skin not found with ID: " + skinId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            
            Skin skin = skinOpt.get();
            
            Map<String, Object> properties = new HashMap<>();
            properties.put("id", skin.getId());
            properties.put("name", skin.getName());
            properties.put("item_type", skin.getItemType().name());
            properties.put("weapon_type", skin.getWeaponType());
            properties.put("skin_name", skin.getSkinName());
            properties.put("rarity", skin.getRarity());
            properties.put("exterior", skin.getExterior());
            
            
            properties.put("has_float", skin.canHaveFloat());
            properties.put("has_pattern", skin.canHavePattern());
            properties.put("has_wear", skin.canHaveWear());

            
            
            Map<String, Object> typeInfo = new HashMap<>();
            typeInfo.put("supports_float", skin.getItemType().hasFloat());
            typeInfo.put("supports_pattern", skin.getItemType().hasPattern());
            typeInfo.put("supports_wear", skin.getItemType().hasWear());

            properties.put("type_capabilities", typeInfo);
            
            logger.debug("Retrieved skin properties for ID: {}", skinId);
            
            return ResponseEntity.ok(properties);
            
        } catch (Exception e) {
            logger.error("Error retrieving skin properties for ID: " + skinId, e);
            return createErrorResponse("Failed to retrieve skin properties", e.getMessage());
        }
    }
    
    
    @GetMapping("/item-types")
    public ResponseEntity<?> getItemTypes() {
        try {
            Map<String, Object> response = new HashMap<>();
            
            
            Map<String, Map<String, Object>> itemTypes = new HashMap<>();
            
            for (ItemType type : ItemType.values()) {
                Map<String, Object> typeInfo = new HashMap<>();
                typeInfo.put("name", type.name());
                typeInfo.put("display_name", formatItemTypeName(type.name()));
                typeInfo.put("has_float", type.hasFloat());
                typeInfo.put("has_pattern", type.hasPattern());
                typeInfo.put("has_wear", type.hasWear());

                
                itemTypes.put(type.name(), typeInfo);
            }
            
            response.put("item_types", itemTypes);
            
            logger.debug("Retrieved all item types");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving item types", e);
            return createErrorResponse("Failed to retrieve item types", e.getMessage());
        }
    }
    
    
    @GetMapping("/weapon-types")
    public ResponseEntity<?> getWeaponTypes() {
        try {
            List<String> weaponTypes = skinService.getAllWeaponTypes();
            
            Map<String, Object> response = new HashMap<>();
            response.put("weapon_types", weaponTypes);
            response.put("count", weaponTypes.size());
            
            logger.debug("Retrieved {} weapon types", weaponTypes.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving weapon types", e);
            return createErrorResponse("Failed to retrieve weapon types", e.getMessage());
        }
    }
    
    
    @GetMapping("/rarities")
    public ResponseEntity<?> getRarities() {
        try {
            List<String> rarities = skinService.getAllRarities();
            
            Map<String, Object> response = new HashMap<>();
            response.put("rarities", rarities);
            response.put("count", rarities.size());
            
            logger.debug("Retrieved {} rarities", rarities.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving rarities", e);
            return createErrorResponse("Failed to retrieve rarities", e.getMessage());
        }
    }
    
    
    @GetMapping("/stats")
    public ResponseEntity<?> getSkinStats() {
        try {
            SkinService.SkinStats stats = skinService.getSkinStats();
            
            Map<String, Object> response = new HashMap<>();
            response.put("total_skins", stats.totalSkins());
            response.put("weapon_count", stats.weaponCount());
            response.put("knife_count", stats.knifeCount());
            response.put("glove_count", stats.gloveCount());

            
            
            if (stats.totalSkins() > 0) {
                Map<String, Double> percentages = new HashMap<>();
                percentages.put("weapons", (double) stats.weaponCount() / stats.totalSkins() * 100);
                percentages.put("knives", (double) stats.knifeCount() / stats.totalSkins() * 100);
                percentages.put("gloves", (double) stats.gloveCount() / stats.totalSkins() * 100);

                response.put("percentages", percentages);
            }
            
            logger.debug("Retrieved skin statistics: {} total skins", stats.totalSkins());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving skin statistics", e);
            return createErrorResponse("Failed to retrieve skin statistics", e.getMessage());
        }
    }
    
    
    @PostMapping("/create-sample-data")
    public ResponseEntity<?> createSampleSkins() {
        try {
            logger.info("Creating sample skins for testing");
            
            // Create sample skins
            skinService.createOrUpdateSkin(
                "AK-47 | Redline (Field-Tested)", 
                ItemType.WEAPON, 
                "AK-47", 
                "Redline", 
                "Classified", 
                "Field-Tested", 
                "https://steamcommunity-a.akamaihd.net/economy/image/ak47_redline.jpg", 
                "AK-47 | Redline (Field-Tested)"
            );
            
            skinService.createOrUpdateSkin(
                "AWP | Dragon Lore (Factory New)", 
                ItemType.WEAPON, 
                "AWP", 
                "Dragon Lore", 
                "Covert", 
                "Factory New", 
                "https://steamcommunity-a.akamaihd.net/economy/image/awp_dragon_lore.jpg", 
                "AWP | Dragon Lore (Factory New)"
            );
            
            skinService.createOrUpdateSkin(
                "M4A4 | Howl (Minimal Wear)", 
                ItemType.WEAPON, 
                "M4A4", 
                "Howl", 
                "Contraband", 
                "Minimal Wear", 
                "https://steamcommunity-a.akamaihd.net/economy/image/m4a4_howl.jpg", 
                "M4A4 | Howl (Minimal Wear)"
            );
            
            skinService.createOrUpdateSkin(
                "Karambit | Fade (Factory New)", 
                ItemType.KNIFE, 
                "Karambit", 
                "Fade", 
                "Covert", 
                "Factory New", 
                "https://steamcommunity-a.akamaihd.net/economy/image/karambit_fade.jpg", 
                "Karambit | Fade (Factory New)"
            );
            
            skinService.createOrUpdateSkin(
                "Glock-18 | Water Elemental (Minimal Wear)", 
                ItemType.WEAPON, 
                "Glock-18", 
                "Water Elemental", 
                "Restricted", 
                "Minimal Wear", 
                "https://steamcommunity-a.akamaihd.net/economy/image/glock_water_elemental.jpg", 
                "Glock-18 | Water Elemental (Minimal Wear)"
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Sample skins created successfully");
            response.put("count", 5);
            
            logger.info("Successfully created 5 sample skins");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error creating sample skins", e);
            return createErrorResponse("Failed to create sample skins", e.getMessage());
        }
    }
    
    
    private String formatItemTypeName(String itemType) {
        return itemType.toLowerCase().replace("_", " ");
    }
    
    
    private ResponseEntity<Map<String, String>> createErrorResponse(String error, String message) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}

