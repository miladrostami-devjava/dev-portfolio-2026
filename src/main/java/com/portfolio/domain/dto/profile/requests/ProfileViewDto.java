package com.portfolio.domain.dto.profile.requests;


import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileViewDto {

    private String firstName;

    private String lastName;

    private String avatarUrl;

    private String bio;
}

