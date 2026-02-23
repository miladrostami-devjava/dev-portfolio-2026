package com.portfolio.services;


import com.portfolio.domain.dto.profile.requests.ProfileEditRequestDto;
import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;

import java.util.Optional;

public interface ProfileService {

    /**
     * Gets profile by user username (as DTO).
     * @param username the user's username
     * @return optional ProfileEditResponseDto
     */
    Optional<ProfileEditResponseDto> getProfileByUsername(String username);

    /**
     * Updates profile with request DTO.
     * @param request the ProfileEditRequestDto
     * @param userId the user ID (for security check)
     * @return updated ProfileEditResponseDto
     */
    ProfileEditResponseDto updateProfile(ProfileEditRequestDto request, Long userId);
}