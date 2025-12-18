package com.example.InvestCS.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "portfolio_items", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "skin_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"user", "skin"})
@EqualsAndHashCode(of = {"id"})
public class PortfolioItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User cannot be null")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skin_id", nullable = false)
    @NotNull(message = "Skin cannot be null")
    private Skin skin;
    
    @Column(nullable = false)
    @Min(value = 1, message = "Quantity must be at least 1")
    @Builder.Default
    private Integer quantity = 1;
    
    @Column(name = "custom_price", precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Custom price cannot be negative")
    private BigDecimal customPrice;
    
    @Column(name = "market_price", precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Market price cannot be negative")
    private BigDecimal marketPrice;
    
    @Column(name = "use_market_price", nullable = false)
    @Builder.Default
    private Boolean useMarketPrice = true;
    
    @Column(name = "float_value", precision = 10, scale = 8)
    @DecimalMin(value = "0.0", message = "Float value must be between 0.0 and 1.0")
    @DecimalMax(value = "1.0", message = "Float value must be between 0.0 and 1.0")
    private BigDecimal floatValue;
    
    @Column(name = "pattern_index")
    @Min(value = 0, message = "Pattern index cannot be negative")
    private Integer patternIndex;
    
    @Column(name = "paint_seed")
    @Min(value = 0, message = "Paint seed cannot be negative")
    private Integer paintSeed;
    
    @Column(name = "stattrak_kills")
    @Min(value = 0, message = "StatTrak kills cannot be negative")
    private Integer stattrakKills;
    
    @Column(name = "souvenir")
    @Builder.Default
    private Boolean souvenir = false;
    
    @Column(name = "added_at", nullable = false)
    @Builder.Default
    private LocalDateTime addedAt = LocalDateTime.now();
    
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    

    
    public PortfolioItem(User user, Skin skin, Integer quantity) {
        this.user = user;
        this.skin = skin;
        this.quantity = quantity;
        LocalDateTime now = LocalDateTime.now();
        this.addedAt = now;
        this.updatedAt = now;
        this.useMarketPrice = true;
        this.souvenir = false;
    }
    
    @PrePersist
    @PreUpdate
    private void validateItemProperties() {
        validateAndCleanProperties();
        this.updatedAt = LocalDateTime.now();
    }
    
    
    public void validateAndCleanProperties() {
        if (skin != null) {
            if (!skin.canHaveFloat()) {
                this.floatValue = null;
            }
            if (!skin.canHavePattern()) {
                this.patternIndex = null;
                this.paintSeed = null;
            }
            if (!skin.canHaveWear()) {
                this.floatValue = null;
            }
        }
    }
    
    public BigDecimal getEffectivePrice() {
        if (Boolean.TRUE.equals(useMarketPrice) && marketPrice != null) {
            return marketPrice;
        } else if (customPrice != null) {
            return customPrice;
        }
        return BigDecimal.ZERO;
    }
    
    public BigDecimal getTotalValue() {
        return getEffectivePrice().multiply(BigDecimal.valueOf(quantity));
    }
    

    
    public boolean canHaveFloat() {
        return skin != null && skin.canHaveFloat();
    }
    
    public boolean canHavePattern() {
        return skin != null && skin.canHavePattern();
    }
    
    public boolean canHaveStickers() {
        return skin != null && skin.canHaveStickers();
    }
    
    public boolean canHavePatches() {
        return skin != null && skin.canHavePatches();
    }
}

