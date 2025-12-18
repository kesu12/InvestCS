package com.example.InvestCS.controller;

import com.example.InvestCS.dto.*;
import com.example.InvestCS.entity.*;
import com.example.InvestCS.repository.SkinRepository;
import com.example.InvestCS.repository.UserRepository;
import com.example.InvestCS.service.*;
import com.example.InvestCS.util.PortfolioMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "*")
public class PortfolioController {
    
    private static final Logger logger = LoggerFactory.getLogger(PortfolioController.class);
    
    @Autowired
    private PortfolioService portfolioService;
    
    @Autowired
    private SteamApiService steamApiService;
    
    @Autowired
    private SkinService skinService;
    
    @Autowired
    private PriceService priceService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SkinRepository skinRepository;
    
    @Autowired
    private PortfolioMapper portfolioMapper;
    
    
    @GetMapping
    public ResponseEntity<?> getPortfolio(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        try {
            User user = getCurrentUser(authentication);
            
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<PortfolioItem> portfolioPage = portfolioService.getUserPortfolio(user, pageable);
            Page<PortfolioItemDto> portfolioDtoPage = portfolioPage.map(portfolioMapper::toDto);
            
            
            PortfolioService.PortfolioStats stats = portfolioService.getPortfolioStats(user);
            PortfolioStatsDto statsDto = portfolioMapper.toDto(stats);
            
            Map<String, Object> response = new HashMap<>();
            response.put("items", portfolioDtoPage.getContent());
            response.put("page", portfolioDtoPage.getNumber());
            response.put("size", portfolioDtoPage.getSize());
            response.put("total_elements", portfolioDtoPage.getTotalElements());
            response.put("total_pages", portfolioDtoPage.getTotalPages());
            response.put("stats", statsDto);
            
            logger.info("Retrieved portfolio for user {}: {} items", 
                    user.getSteamId(), portfolioDtoPage.getTotalElements());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving portfolio", e);
            return createErrorResponse("Failed to retrieve portfolio", e.getMessage());
        }
    }
    
    
    @GetMapping("/test-steam-api")
    public ResponseEntity<?> testSteamApi() {
        try {
            String testSteamId = "76561198040944821";
            logger.info("Testing Steam API with public Steam ID: {}", testSteamId);
            
            List<SteamItemDto> steamItems = steamApiService.getUserInventory(testSteamId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Steam API test completed");
            response.put("steam_id", testSteamId);
            response.put("items_found", steamItems.size());
            response.put("sample_items", steamItems.stream().limit(3).collect(java.util.stream.Collectors.toList()));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Steam API test failed", e);
            return createErrorResponse("Steam API test failed", e.getMessage());
        }
    }

    @PostMapping("/import")
    public ResponseEntity<?> importFromSteam(Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            
            logger.info("Starting Steam inventory import for user: {}", user.getSteamId());
            
            
            List<SteamItemDto> steamItems = steamApiService.getUserInventory(user.getSteamId());
            
            int importedCount = 0;
            int skippedCount = 0;
            
            for (SteamItemDto steamItem : steamItems) {
                try {
                    
                    Skin skin = findOrCreateSkin(steamItem);
                    
                    
                    BigDecimal marketPrice = null;
                    if (skin.getMarketHashName() != null) {
                        marketPrice = steamApiService.getMarketPrice(skin.getMarketHashName());
                    }
                    
                    
                    PortfolioItem portfolioItem = portfolioService.addPortfolioItem(
                            user, skin, steamItem.getQuantity(),
                            steamItem.getFloatValue(), steamItem.getPatternIndex(),
                            null, true);
                    
                    
                    if (marketPrice != null) {
                        portfolioItem.setMarketPrice(marketPrice);
                        
                    }
                    
                    importedCount++;
                    
                } catch (Exception e) {
                    logger.warn("Failed to import item: {} - {}", steamItem.getName(), e.getMessage());
                    skippedCount++;
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Steam inventory import completed");
            response.put("imported_items", importedCount);
            response.put("skipped_items", skippedCount);
            response.put("total_steam_items", steamItems.size());
            
            logger.info("Steam import completed for user {}: {} imported, {} skipped", 
                    user.getSteamId(), importedCount, skippedCount);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error importing Steam inventory", e);
            return createErrorResponse("Failed to import Steam inventory", e.getMessage());
        }
    }
    
    
    @PostMapping("/items")
    public ResponseEntity<?> addPortfolioItem(
            Authentication authentication,
            @Valid @RequestBody AddPortfolioItemRequest request) {
        
        try {
            User user = getCurrentUser(authentication);
            
            
            Skin skin = skinRepository.findById(request.getSkinId())
                    .orElseThrow(() -> new IllegalArgumentException("Skin not found: " + request.getSkinId()));
            
            
            BigDecimal marketPrice = null;
            if (Boolean.TRUE.equals(request.getUseMarketPrice()) && skin.getMarketHashName() != null) {
                marketPrice = steamApiService.getMarketPrice(skin.getMarketHashName());
            }
            
            
            PortfolioItem portfolioItem = portfolioService.addPortfolioItem(
                    user, skin, request.getQuantity(),
                    request.getFloatValue(), request.getPatternIndex(),
                    request.getCustomPrice(), request.getUseMarketPrice());
            
            
            if (request.getPaintSeed() != null || request.getStattrakKills() != null || 
                request.getSouvenir() != null) {
                portfolioItem = portfolioService.updateItemProperties(
                        portfolioItem.getId(),
                        request.getFloatValue(),
                        request.getPatternIndex(),
                        request.getPaintSeed(),
                        request.getStattrakKills(),
                        request.getSouvenir());
            }
            
            
            if (marketPrice != null) {
                portfolioItem.setMarketPrice(marketPrice);
            }
            
            PortfolioItemDto responseDto = portfolioMapper.toDto(portfolioItem);
            
            logger.info("Added portfolio item for user {}: {} x{}", 
                    user.getSteamId(), skin.getName(), request.getQuantity());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request for adding portfolio item: {}", e.getMessage());
            return createErrorResponse("Invalid request", e.getMessage());
        } catch (Exception e) {
            logger.error("Error adding portfolio item", e);
            return createErrorResponse("Failed to add portfolio item", e.getMessage());
        }
    }
    
    
    @PutMapping("/items/{itemId}")
    public ResponseEntity<?> updatePortfolioItem(
            Authentication authentication,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdatePortfolioItemRequest request) {
        
        try {
            User user = getCurrentUser(authentication);
            
            
            PortfolioItem item = portfolioService.getUserPortfolioItems(user).stream()
                    .filter(pi -> pi.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Portfolio item not found or not owned by user"));
            
            
            if (request.getQuantity() != null) {
                item = portfolioService.updateQuantity(itemId, request.getQuantity());
            }
            
            
            if (request.getCustomPrice() != null || request.getUseMarketPrice() != null) {
                item = portfolioService.updatePrice(itemId, request.getCustomPrice(), request.getUseMarketPrice());
                
                
                if (Boolean.TRUE.equals(request.getUseMarketPrice()) && item.getSkin().getMarketHashName() != null) {
                    BigDecimal marketPrice = steamApiService.getMarketPrice(item.getSkin().getMarketHashName());
                    if (marketPrice != null) {
                        item.setMarketPrice(marketPrice);
                    }
                }
            }
            
            
            if (request.getFloatValue() != null || request.getPatternIndex() != null || 
                request.getPaintSeed() != null || request.getStattrakKills() != null || 
                request.getSouvenir() != null) {
                item = portfolioService.updateItemProperties(
                        itemId,
                        request.getFloatValue(),
                        request.getPatternIndex(),
                        request.getPaintSeed(),
                        request.getStattrakKills(),
                        request.getSouvenir());
            }
            
            PortfolioItemDto responseDto = portfolioMapper.toDto(item);
            
            logger.info("Updated portfolio item {} for user {}", itemId, user.getSteamId());
            
            return ResponseEntity.ok(responseDto);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request for updating portfolio item: {}", e.getMessage());
            return createErrorResponse("Invalid request", e.getMessage());
        } catch (Exception e) {
            logger.error("Error updating portfolio item", e);
            return createErrorResponse("Failed to update portfolio item", e.getMessage());
        }
    }
    
    
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> deletePortfolioItem(
            Authentication authentication,
            @PathVariable Long itemId) {
        
        try {
            User user = getCurrentUser(authentication);
            
            
            boolean itemExists = portfolioService.getUserPortfolioItems(user).stream()
                    .anyMatch(pi -> pi.getId().equals(itemId));
            
            if (!itemExists) {
                return createErrorResponse("Not found", "Portfolio item not found or not owned by user");
            }
            
            portfolioService.removePortfolioItem(itemId);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Portfolio item deleted successfully");
            
            logger.info("Deleted portfolio item {} for user {}", itemId, user.getSteamId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error deleting portfolio item", e);
            return createErrorResponse("Failed to delete portfolio item", e.getMessage());
        }
    }
    
    
    @GetMapping("/items/{itemId}/properties")
    public ResponseEntity<?> getItemProperties(
            Authentication authentication,
            @PathVariable Long itemId) {
        
        try {
            User user = getCurrentUser(authentication);
            
            PortfolioItem item = portfolioService.getUserPortfolioItems(user).stream()
                    .filter(pi -> pi.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Portfolio item not found or not owned by user"));
            
            Map<String, Object> properties = new HashMap<>();
            properties.put("can_have_float", item.canHaveFloat());
            properties.put("can_have_pattern", item.canHavePattern());
            properties.put("item_type", item.getSkin().getItemType().name());
            properties.put("weapon_type", item.getSkin().getWeaponType());
            
            return ResponseEntity.ok(properties);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request for item properties: {}", e.getMessage());
            return createErrorResponse("Invalid request", e.getMessage());
        } catch (Exception e) {
            logger.error("Error getting item properties", e);
            return createErrorResponse("Failed to get item properties", e.getMessage());
        }
    }
    
    
    private User getCurrentUser(Authentication authentication) {
        String steamId = authentication.getName();
        return userRepository.findBySteamId(steamId)
                .orElseThrow(() -> new RuntimeException("User not found: " + steamId));
    }
    
    
    private Skin findOrCreateSkin(SteamItemDto steamItem) {
        
        if (steamItem.getMarketHashName() != null) {
            return skinService.getSkinByMarketHashName(steamItem.getMarketHashName())
                    .orElseGet(() -> createSkinFromSteamItem(steamItem));
        }
        
        
        return skinService.getSkinByName(steamItem.getName())
                .orElseGet(() -> createSkinFromSteamItem(steamItem));
    }
    
    
    private Skin createSkinFromSteamItem(SteamItemDto steamItem) {
        
        SkinService.ItemClassification classification = skinService.classifyItem(steamItem.getName());
        
        return skinService.createOrUpdateSkin(
                steamItem.getName(),
                classification.itemType(),
                classification.weaponType(),
                classification.skinName(),
                classification.rarity(),
                classification.exterior(),
                null, 
                steamItem.getMarketHashName()
        );
    }

    
    private ResponseEntity<Map<String, String>> createErrorResponse(String error, String message) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}

