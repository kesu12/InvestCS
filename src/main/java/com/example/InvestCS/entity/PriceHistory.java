package com.example.InvestCS.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "price_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"skin"})
@EqualsAndHashCode(of = {"id"})
public class PriceHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skin_id", nullable = false)
    @NotNull(message = "Skin cannot be null")
    private Skin skin;
    
    @Column(nullable = false, precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal price;
    
    @Column(nullable = false, length = 50)
    @NotBlank(message = "Source cannot be blank")
    private String source; 
    
    @Column(name = "recorded_at", nullable = false)
    @Builder.Default
    private LocalDateTime recordedAt = LocalDateTime.now();
    
    
    public PriceHistory(Skin skin, BigDecimal price, String source) {
        this.skin = skin;
        this.price = price;
        this.source = source;
        this.recordedAt = LocalDateTime.now();
    }
}

