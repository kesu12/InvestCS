package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class PortfolioItemDto {
    
    @JsonProperty("id")
    private Long id;
    
    @JsonProperty("skin")
    private SkinDto skin;
    
    @JsonProperty("quantity")
    private Integer quantity;
    
    @JsonProperty("custom_price")
    private BigDecimal customPrice;
    
    @JsonProperty("market_price")
    private BigDecimal marketPrice;
    
    @JsonProperty("use_market_price")
    private Boolean useMarketPrice;
    
    @JsonProperty("effective_price")
    private BigDecimal effectivePrice;
    
    @JsonProperty("total_value")
    private BigDecimal totalValue;
    
    @JsonProperty("float_value")
    private BigDecimal floatValue;
    
    @JsonProperty("pattern_index")
    private Integer patternIndex;
    
    @JsonProperty("paint_seed")
    private Integer paintSeed;
    
    @JsonProperty("stattrak_kills")
    private Integer stattrakKills;
    
    @JsonProperty("souvenir")
    private Boolean souvenir;
    

    
    @JsonProperty("added_at")
    private LocalDateTime addedAt;
    
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}

