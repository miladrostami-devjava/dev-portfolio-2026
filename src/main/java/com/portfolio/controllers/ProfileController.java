package com.portfolio.controllers;


import com.portfolio.domain.dto.profile.requests.ProfileEditRequestDto;
import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.services.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Tag(name = "Profile", description = "Endpoints for viewing and updating user profile")
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")  // Applies JWT requirement to all methods
public class ProfileController {

    private final ProfileService profileService;

    @Operation(
            summary = "Get current user's profile",
            description = "Retrieves the profile information of the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileEditResponseDto.class))
            ),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @GetMapping("/me")
    // Admin only for now – could be extended to regular users later
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProfileEditResponseDto> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        Optional<ProfileEditResponseDto> profile = profileService.getProfileByUsername(username);
        return profile.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Update current user's profile",
            description = "Updates profile fields for the authenticated user. " +
                    "Only provided fields will be updated (partial update)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileEditResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PutMapping("/me")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProfileEditResponseDto> updateMyProfile(
            @Valid @RequestBody ProfileEditRequestDto request,
            Authentication authentication) {

        String username = authentication.getName();
        /// We assume the profile ID is the same as the user ID – if it is different, it should be changed
// In real practice we usually get the userId from the token or service
        Long userId = 1L; // ← You should get this from the SecurityContext or service (simple example)

        ProfileEditResponseDto updated = profileService.updateProfile(request, userId);
        return ResponseEntity.ok(updated);
    }
}