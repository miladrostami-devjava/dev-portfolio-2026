package com.portfolio.controllers.project;

import com.portfolio.domain.dto.project.request.ProjectRequestDto;
import com.portfolio.domain.dto.project.response.ProjectResponseDto;
import com.portfolio.services.project.ProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Slf4j
@Tag(name = "Projects", description = "API endpoints for managing projects (portfolio items)")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // ────────────────────────────────────────────────
    // Public Endpoints (Cached & No Auth Required)
    // ────────────────────────────────────────────────

    @Operation(summary = "Get all projects", description = "Returns a list of all projects. Cached for performance.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successful retrieval of all projects",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<List<ProjectResponseDto>>> getAllProjects() {
        log.info("Received request to get all projects");
        List<ProjectResponseDto> projects = projectService.getAllProjects();
        return ResponseEntity.ok(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<List<ProjectResponseDto>>builder()
                        .success(true)
                        .message("Projects retrieved successfully")
                        .data(projects)
                        .timestamp(Instant.now())
                        .status(HttpStatus.OK.value())
                        .path("/api/projects")
                        .build()
        );
    }








    @Operation(summary = "Get featured projects", description = "Returns list of featured/pinned projects.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Featured projects retrieved",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.portfolio.domain.dto.api.resonses.ApiResponse.class)
                    )
            )
    })
    @GetMapping("/featured")
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<List<ProjectResponseDto>>> getFeaturedProjects() {
        List<ProjectResponseDto> featured = projectService.getFeaturedProjects();
        return ResponseEntity.ok(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<List<ProjectResponseDto>>builder()
                        .success(true)
                        .message("Featured projects retrieved")
                        .data(featured)
                        .timestamp(Instant.now())
                        .status(HttpStatus.OK.value())
                        .path("/api/projects/featured")
                        .build()
        );
    }


    @Operation(summary = "Get most recently updated projects")
    @ApiResponse(responseCode = "200", description = "List of recent projects")
    @GetMapping("/recent")
    public ResponseEntity<List<ProjectResponseDto>> getRecent() {
        return ResponseEntity.ok(projectService.getRecentProjects());
    }

    @Operation(summary = "Search projects", description = "Search projects by keyword in title or description")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Search results retrieved",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.portfolio.domain.dto.api.resonses.ApiResponse.class)
                    )
            )
    })
    @GetMapping("/search")
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<List<ProjectResponseDto>>> searchProjects(
            @RequestParam(required = false) String keyword) {
        List<ProjectResponseDto> results = projectService.searchProjects(keyword);
        return ResponseEntity.ok(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<List<ProjectResponseDto>>builder()
                        .success(true)
                        .message("Search results for: " + (keyword != null ? keyword : "all"))
                        .data(results)
                        .timestamp(Instant.now())
                        .status(HttpStatus.OK.value())
                        .path("/api/projects/search")
                        .build()
        );
    }

    // ────────────────────────────────────────────────
    // Admin Endpoints (Require ROLE_ADMIN + JWT)
    // ────────────────────────────────────────────────

    @Operation(summary = "Create a new project", description = "Admin only - creates a new project entry")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<ProjectResponseDto>> createProject(
            @Valid @RequestBody ProjectRequestDto request) {
        log.info("Admin creating new project: title={}", request.getTitle());
        ProjectResponseDto created = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<ProjectResponseDto>builder()
                        .success(true)
                        .message("Project created successfully")
                        .data(created)
                        .timestamp(Instant.now())
                        .status(HttpStatus.CREATED.value())
                        .path("/api/projects")
                        .build()
        );
    }

    @Operation(summary = "Update an existing project", description = "Admin only - updates project by ID")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<ProjectResponseDto>> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequestDto request) {
        log.info("Admin updating project id={}", id);
        ProjectResponseDto updated = projectService.updateProject(id, request);
        return ResponseEntity.ok(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<ProjectResponseDto>builder()
                        .success(true)
                        .message("Project updated successfully")
                        .data(updated)
                        .timestamp(Instant.now())
                        .status(HttpStatus.OK.value())
                        .path("/api/projects/" + id)
                        .build()
        );
    }

    @Operation(summary = "Delete a project", description = "Admin only - deletes project by ID")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<Void>> deleteProject(@PathVariable Long id) {
        log.info("Admin deleting project id={}", id);
        projectService.deleteProject(id);
        return ResponseEntity.ok(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<Void>builder()
                        .success(true)
                        .message("Project deleted successfully")
                        .timestamp(Instant.now())
                        .status(HttpStatus.OK.value())
                        .path("/api/projects/" + id)
                        .build()
        );
    }





        // ────────────────────────────────────────────────
        // Public Endpoints (Cached & No Auth Required)
        // ────────────────────────────────────────────────



    @Operation(summary = "Get project by slug", description = "Returns a single project by its slug. Cached.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Project found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @GetMapping("/{slug}")
    public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<ProjectResponseDto>> getProjectBySlug(
            @PathVariable @Parameter(description = "Unique slug of the project") String slug) {
        log.info("Fetching project with slug: {}", slug);
        ProjectResponseDto project = projectService.getProjectBySlug(slug);
        return ResponseEntity.ok(
                com.portfolio.domain.dto.api.resonses.ApiResponse.<ProjectResponseDto>builder()
                        .success(true)
                        .message("Project retrieved successfully")
                        .data(project)
                        .timestamp(Instant.now())
                        .status(HttpStatus.OK.value())
                        .path("/api/projects/" + slug)
                        .build()
        );
    }







        @Operation(
                summary = "Increment project view count",
                description = "Increments the view count of a project by its slug."
        )
        @ApiResponses({
                @ApiResponse(responseCode = "200", description = "View count incremented successfully"),
                @ApiResponse(responseCode = "404", description = "Project not found")
        })
        @PatchMapping("/{slug}/view")
        public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<Void>> incrementViewCount(
                @PathVariable
                @Parameter(description = "Slug of the project") String slug
        ) {
            log.info("Incrementing view count for project slug: {}", slug);

            projectService.incrementViewCount(slug);

            return ResponseEntity.ok(
                    com.portfolio.domain.dto.api.resonses.ApiResponse.<Void>builder()
                            .success(true)
                            .message("View count incremented successfully")
                            .timestamp(Instant.now())
                            .status(HttpStatus.OK.value())
                            .path("/api/projects/" + slug + "/view")
                            .build()
            );
        }


        @Operation(
                summary = "Get top viewed projects",
                description = "Returns the top N most viewed projects. Cached."
        )
        @ApiResponses({
                @ApiResponse(
                        responseCode = "200",
                        description = "Top viewed projects retrieved successfully",
                        content = @Content(
                                mediaType = "application/json",
                                schema = @Schema(implementation = ApiResponse.class)
                        )
                )
        })
        @GetMapping("/top-viewed")
        public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<List<ProjectResponseDto>>> getTopViewedProjects(
                @Parameter(description = "Number of projects to return", example = "5")
                @RequestParam(defaultValue = "5") int limit
        ) {
            log.info("Fetching top {} viewed projects", limit);

            List<ProjectResponseDto> projects = projectService.getTopViewedProjects(limit);

            return ResponseEntity.ok(
                    com.portfolio.domain.dto.api.resonses.ApiResponse.<List<ProjectResponseDto>>builder()
                            .success(true)
                            .message("Top viewed projects retrieved successfully")
                            .data(projects)
                            .timestamp(Instant.now())
                            .status(HttpStatus.OK.value())
                            .path("/api/projects/top-viewed?limit=" + limit)
                            .build()
            );
        }

        @Operation(
                summary = "Get projects by tag",
                description = "Returns projects filtered by tag name. Cached."
        )
        @ApiResponses({
                @ApiResponse(
                        responseCode = "200",
                        description = "Projects retrieved successfully by tag",
                        content = @Content(
                                mediaType = "application/json",
                                schema = @Schema(implementation = ApiResponse.class)
                        )
                ),
                @ApiResponse(responseCode = "404", description = "No projects found for given tag")
        })
        @GetMapping("/tag/{tag}")
        public ResponseEntity<com.portfolio.domain.dto.api.resonses.ApiResponse<List<ProjectResponseDto>>> getProjectsByTag(
                @PathVariable
                @Parameter(description = "Tag name") String tag
        ) {
            log.info("Fetching projects by tag: {}", tag);

            List<ProjectResponseDto> projects = projectService.getProjectsByTag(tag);

            return ResponseEntity.ok(
                    com.portfolio.domain.dto.api.resonses.ApiResponse.<List<ProjectResponseDto>>builder()
                            .success(true)
                            .message("Projects retrieved successfully for tag: " + tag)
                            .data(projects)
                            .timestamp(Instant.now())
                            .status(HttpStatus.OK.value())
                            .path("/api/projects/tag/" + tag)
                            .build()
            );
        }







}