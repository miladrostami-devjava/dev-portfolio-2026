package com.portfolio.domain.dto.profile.responses;


import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileEditResponseDto {

    private Long profileId;

    private String firstName;

    private String lastName;

    private String phone;

    private String avatarUrl;

    private String bio;

    private LocalDate birthDate;

    private Instant updatedAt;
}

