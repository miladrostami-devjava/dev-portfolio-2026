package com.portfolio.domain.dto.auth.responses;


import lombok.*;

import java.util.Set;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {

    private String accessToken;

    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer ";

    private Long expiresIn;

    private Long userId;

    private String username;

    private String email;

    private Set<String> roles;
}
