package com.collincorp.marketplace.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoogleLoginDto {

    @NotBlank(message = "Google ID token is required")
    private String idToken;
}
