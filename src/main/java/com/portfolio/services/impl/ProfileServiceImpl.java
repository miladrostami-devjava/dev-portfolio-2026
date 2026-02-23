package com.portfolio.services.impl;


import com.portfolio.domain.dto.profile.requests.ProfileEditRequestDto;
import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.domain.entities.Profile;
import com.portfolio.domain.mapper.ProfileMapper;
import com.portfolio.exceptions.exception.ProfileNotFoundException;
import com.portfolio.exceptions.exception.ProfileUpdateFailedException;
import com.portfolio.repositories.ProfileRepository;
import com.portfolio.services.ProfileService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileServiceImpl implements ProfileService {
    private static final Logger log = LoggerFactory.getLogger(ProfileServiceImpl.class);

    private final ProfileRepository profileRepository;
    private final ProfileMapper profileMapper;

    @Override
    public Optional<ProfileEditResponseDto> getProfileByUsername(String username) {
        log.debug("Fetching profile for username: {}", username);

        Optional<ProfileEditResponseDto> profileDto = profileRepository.findByUserUsername(username)
                .map(profileMapper::toResponse);

        if (profileDto.isPresent()) {
            log.debug("Profile found and mapped for username: {}", username);
        } else {
            log.debug("No profile found for username: {}", username);
        }

        return profileDto;
    }

    @Override
    @Transactional
    public ProfileEditResponseDto updateProfile(ProfileEditRequestDto request, Long userId) {

        log.info("Starting profile update for userId: {}", userId);

        Profile profile = profileRepository.findById(userId) // assuming profile ID == user ID for simplicity
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found for user ID: " + userId));

        log.debug("Profile loaded successfully for update - userId: {}", userId);

        // Business logic: validate or apply rules (e.g., bio length already in DTO @Size)
        try {
            log.trace("Applying updates from DTO to profile entity for userId: {}", userId);
            profileMapper.updateProfileFromDto(request, profile);

            log.debug("Saving updated profile to database - userId: {}", userId);
            Profile updated = profileRepository.save(profile);

            log.info("Profile successfully updated and saved - userId: {}", userId);

            ProfileEditResponseDto response = profileMapper.toResponse(updated);
            log.debug("Profile response DTO created successfully");

            return response;
        } catch (Exception e) {
            log.error("Profile update failed for userId: {} - error: {}", userId, e.getMessage(), e);
            throw new ProfileUpdateFailedException("Failed to update profile: " + e.getMessage());
        }
    }
}
