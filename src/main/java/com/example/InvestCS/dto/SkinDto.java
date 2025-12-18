package com.example.InvestCS.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class SkinDto {
    
    @JsonProperty("id")
    private Long id;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("item_type")
    private String itemType;
    
    @JsonProperty("weapon_type")
    private String weaponType;
    
    @JsonProperty("skin_name")
    private String skinName;
    
    @JsonProperty("rarity")
    private String rarity;
    
    @JsonProperty("exterior")
    private String exterior;
    
    @JsonProperty("image_url")
    private String imageUrl;
    
    @JsonProperty("market_hash_name")
    private String marketHashName;
    
    @JsonProperty("has_float")
    private Boolean hasFloat;
    
    @JsonProperty("has_pattern")
    private Boolean hasPattern;
    
    @JsonProperty("has_wear")
    private Boolean hasWear;
    
    @JsonProperty("can_have_stickers")
    private Boolean canHaveStickers;
    
    @JsonProperty("can_have_patches")
    private Boolean canHavePatches;
}

