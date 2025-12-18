package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class PortfolioStatsDto {
    
    @JsonProperty("total_items")
    private Long totalItems;
    
    @JsonProperty("total_quantity")
    private Long totalQuantity;
    
    @JsonProperty("total_value")
    private BigDecimal totalValue;
    

}

