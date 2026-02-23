package com.portfolio.services.project;


import com.portfolio.domain.dto.project.request.ProjectRequestDto;
import com.portfolio.domain.dto.project.response.ProjectResponseDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProjectService {

    // ====================== Public (Cacheable) ======================
    List<ProjectResponseDto> getAllProjects();
    ProjectResponseDto getProjectBySlug(String slug);
    List<ProjectResponseDto> getFeaturedProjects();

    @Cacheable(value = "projects", key = "'recent'")
    List<ProjectResponseDto> getRecentProjects();

    List<ProjectResponseDto> getTopViewedProjects(int limit);
    List<ProjectResponseDto> getProjectsByTag(String tag);
    List<ProjectResponseDto> searchProjects(String keyword);
    Page<ProjectResponseDto> getProjectsPaginated(Pageable pageable);

    // ====================== Admin (Cache Evict) ======================
    ProjectResponseDto createProject(ProjectRequestDto request);
    ProjectResponseDto updateProject(Long id, ProjectRequestDto request);
    void deleteProject(Long id);
    void incrementViewCount(String slug);
}
