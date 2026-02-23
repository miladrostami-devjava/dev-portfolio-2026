package com.portfolio.controllers;


import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.services.ProfileService;
import com.portfolio.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Tag(name = "Admin Panel", description = "Admin dashboard and management endpoints (ROLE_ADMIN required)")
@RestController
@RequestMapping("/paneladmin")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
// All methods in this controller require ROLE_ADMIN
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final ProfileService profileService;

    @Operation(
            summary = "Get admin dashboard overview",
            description = "Returns basic information for the admin dashboard (e.g., current profile)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Dashboard data retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileEditResponseDto.class))
            ),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (missing ROLE_ADMIN)")
    })
    @GetMapping("/dashboard")
    public ResponseEntity<ProfileEditResponseDto> getDashboard(Authentication authentication) {
        String username = authentication.getName();
        Optional<ProfileEditResponseDto> profile = profileService.getProfileByUsername(username);
        return profile.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "View any user's profile (admin only)",
            description = "Allows admin to view profile of any user by username."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "User or profile not found")
    })
    @GetMapping("/users/{username}/profile")
    public ResponseEntity<ProfileEditResponseDto> getUserProfile(
            @Parameter(description = "Username of the user", required = true)
            @PathVariable String username) {

        Optional<ProfileEditResponseDto> profile = profileService.getProfileByUsername(username);
        return profile.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
