package com.portfolio.domain.dto.profile.requests;


import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileEditRequestDto {

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    private String phone;

    private String avatarUrl;

    @Size(max = 500)
    private String bio;

    private LocalDate birthDate;
}

