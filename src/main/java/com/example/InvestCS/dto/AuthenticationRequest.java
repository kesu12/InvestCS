package com.example.InvestCS.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"openIdResponse"})
@EqualsAndHashCode
public class AuthenticationRequest {
    
    @NotBlank(message = "Steam OpenID response cannot be blank")
    private String openIdResponse;
}

