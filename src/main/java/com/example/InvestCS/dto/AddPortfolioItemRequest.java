package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class AddPortfolioItemRequest {
    
    @JsonProperty("skin_id")
    @NotNull(message = "Skin ID is required")
    private Long skinId;
    
    @JsonProperty("quantity")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Builder.Default
    private Integer quantity = 1;
    
    @JsonProperty("float_value")
    @DecimalMin(value = "0.0", message = "Float value must be between 0.0 and 1.0")
    @DecimalMax(value = "1.0", message = "Float value must be between 0.0 and 1.0")
    private BigDecimal floatValue;
    
    @JsonProperty("pattern_index")
    @Min(value = 0, message = "Pattern index cannot be negative")
    private Integer patternIndex;
    
    @JsonProperty("paint_seed")
    @Min(value = 0, message = "Paint seed cannot be negative")
    private Integer paintSeed;
    
    @JsonProperty("stattrak_kills")
    @Min(value = 0, message = "StatTrak kills cannot be negative")
    private Integer stattrakKills;
    
    @JsonProperty("souvenir")
    private Boolean souvenir;
    
    @JsonProperty("custom_price")
    @DecimalMin(value = "0.0", message = "Custom price cannot be negative")
    private BigDecimal customPrice;
    
    @JsonProperty("use_market_price")
    @Builder.Default
    private Boolean useMarketPrice = true;
}

