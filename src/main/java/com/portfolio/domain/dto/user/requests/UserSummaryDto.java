package com.portfolio.domain.dto.user.requests;


import lombok.*;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {

    private Long id;

    private String username;

    private String email;

    private Set<String> roles;
}
