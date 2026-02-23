package com.portfolio.domain.dto.user.requests;


import com.portfolio.domain.dto.profile.requests.ProfileViewDto;
import lombok.*;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailsDto {

    private Long id;

    private String username;

    private String email;

    private Boolean enabled;

    private Set<String> roles;

    private ProfileViewDto profile;
}

