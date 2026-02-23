package com.portfolio.controllers;


import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.services.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;


@Tag(name = "Public", description = "Publicly accessible endpoints without authentication")
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class PublicController {

    private final ProfileService profileService;

    @Operation(
            summary = "Get public profile for main page",
            description = "Retrieves the admin's profile information visible to all visitors. " +
                    "No authentication required. Returns the latest/only profile in single-user mode."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileEditResponseDto.class))
            ),
            @ApiResponse(responseCode = "404", description = "No profile found")
    })
    @GetMapping("/profile")
    public ResponseEntity<ProfileEditResponseDto> getPublicProfile() {
        // Single-user assumption: always return "admin" profile (you can change by ID or other method)
        Optional<ProfileEditResponseDto> profile = profileService.getProfileByUsername("admin");
        return profile.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
