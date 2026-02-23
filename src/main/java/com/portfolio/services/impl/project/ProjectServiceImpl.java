package com.portfolio.services.impl.project;

import com.portfolio.domain.dto.project.request.ProjectRequestDto;
import com.portfolio.domain.dto.project.response.ProjectResponseDto;
import com.portfolio.domain.entities.project.Project;
import com.portfolio.domain.entities.project.Tag;
import com.portfolio.domain.mapper.project.ProjectMapper;
import com.portfolio.domain.mapper.project.TagRepository;
import com.portfolio.exceptions.exception.project.ProjectNotFoundException;
import com.portfolio.repositories.project.ProjectRepository;
import com.portfolio.services.project.ProjectService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
//@Transactional(readOnly = true)
@Transactional
@CacheConfig(cacheNames = "projects")
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final TagRepository tagRepository;

    @Override
    @Cacheable(key = "'all'")
    public List<ProjectResponseDto> getAllProjects() {
        log.debug("Fetching all projects from database");
        List<ProjectResponseDto> projects = projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
        log.info("Retrieved {} projects", projects.size());
        return projects;
    }

    @Override
    @Cacheable(key = "'slug:' + #slug")
    public ProjectResponseDto getProjectBySlug(String slug) {
        log.debug("Fetching project by slug: {}", slug);
        Project project = projectRepository.findBySlug(slug)
                .orElseThrow(() -> {
                    log.warn("Project not found for slug: {}", slug);
                    return new ProjectNotFoundException("Project not found with slug: " + slug);
                });
        ProjectResponseDto dto = projectMapper.toResponse(project);
        log.debug("Project found: id={}, title={}", project.getId(), project.getTitle());
        return dto;
    }

    @Override
    @Cacheable(key = "'featured'")
    public List<ProjectResponseDto> getFeaturedProjects() {
        log.debug("Fetching featured projects");
        List<ProjectResponseDto> featured = projectRepository.findByFeaturedTrueOrderByCreatedAtDesc().stream()
                .map(projectMapper::toResponse)
                .toList();
        log.info("Retrieved {} featured projects", featured.size());
        return featured;
    }

    @Override
    @Cacheable( key = "'recent'")
    public List<ProjectResponseDto> getRecentProjects() {
        return projectRepository.findTop10ByOrderByUpdatedAtDesc()
                .stream()
                .map(projectMapper::toResponse)
                .toList();
    }




    @Override
  //  @Cacheable(value = "projects",key = "'search:' + #keyword")
    @Cacheable(key = "'search:' + #keyword")
    public List<ProjectResponseDto> searchProjects(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            log.debug("Search keyword is empty - returning all projects");
            return getAllProjects(); // fallback به لیست کامل
        }

        log.debug("Searching projects with keyword: {}", keyword);
        List<ProjectResponseDto> results = projectRepository.searchProjects(keyword.trim())
                .stream()
                .map(projectMapper::toResponse)
                .toList();
        log.info("Search for '{}' returned {} results", keyword, results.size());
        return results;
    }



    @Override
    @CacheEvict(allEntries = true)
    @Transactional
    public ProjectResponseDto createProject(ProjectRequestDto request) {
        log.info("Creating new project: title={}", request.getTitle());

        Project project = projectMapper.toEntity(request);
        project.setSlug(generateSlug(request.getTitle()));

        // === IMPORTANT: Resolve Tags before saving project ===
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<Tag> resolvedTags = new HashSet<>();

            for (String tagName : request.getTags()) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> {
                            log.debug("Creating new tag: {}", tagName);
                            Tag newTag = Tag.builder().name(tagName).build();
                            return tagRepository.save(newTag); // Save the new Tag
                        });
                resolvedTags.add(tag);
            }

            project.setTags(resolvedTags);
            log.debug("Assigned {} tags to project: {}", resolvedTags.size(), request.getTags());
        }

        log.debug("Generated slug: {}", project.getSlug());

        Project saved = projectRepository.save(project);

        log.info("Project created successfully: id={}, slug={}", saved.getId(), saved.getSlug());

        return projectMapper.toResponse(saved);
    }

    @Override
  //  @CacheEvict(value = "projects",key = "'slug:' + #slug")
    @CacheEvict(allEntries = true)
    @CachePut(key = "'slug:' + #slug")
    @Transactional
    public ProjectResponseDto updateProject(Long id, ProjectRequestDto request) {
        log.info("Updating project: id={}", id);

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Project not found for update: id={}", id);
                    return new ProjectNotFoundException("Project not found with id: " + id);
                });

        projectMapper.updateProjectFromDto(request,project);

        // === Important: Resolve Tags before updating ===
        if (request.getTags() != null) {
            Set<Tag> resolvedTags = new HashSet<>();

            for (String tagName : request.getTags()) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> {
                            log.debug("Creating new tag during update: {}", tagName);
                            Tag newTag = Tag.builder().name(tagName).build();
                            return tagRepository.save(newTag); // Save new Tag
                        });
                resolvedTags.add(tag);
            }

            project.setTags(resolvedTags);
            log.debug("Updated project with {} tags", resolvedTags.size());
        } else {
// If tags in request was null, you can keep or empty the previous ones
            project.setTags(new HashSet<>());
        }


        projectMapper.updateProjectFromDto(request, project);
        Project updated = projectRepository.save(project);

        log.info("Project updated successfully: id={}, title={}", updated.getId(), updated.getTitle());

        return projectMapper.toResponse(updated);
    }

    @Override
    @CacheEvict(allEntries = true)
    @Transactional
    public void deleteProject(Long id) {
        log.info("Deleting project: id={}", id);

        if (!projectRepository.existsById(id)) {
            log.warn("Attempt to delete non-existent project: id={}", id);
            throw new ProjectNotFoundException("Project not found with id: " + id);
        }

        projectRepository.deleteById(id);
        log.info("Project deleted successfully: id={}", id);
    }



    // Helper method for creating slug
    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    @Override
    @Cacheable(key = "'paginated:page:' + #pageable.pageNumber + ':size:' + #pageable.pageSize")
    public Page<ProjectResponseDto> getProjectsPaginated(Pageable pageable) {
        log.debug("Fetching paginated projects: page={}, size={}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Project> projectPage = projectRepository.findAll(pageable);
        Page<ProjectResponseDto> dtoPage = projectPage.map(projectMapper::toResponse);

        log.info("Paginated result: page={}, total elements={}, total pages={}",
                pageable.getPageNumber(), dtoPage.getTotalElements(), dtoPage.getTotalPages());

        return dtoPage;
    }

    @Override
  //  @CacheEvict(key = "'slug:' + #slug")
    @CacheEvict(allEntries = true)
    @Modifying

    public void incrementViewCount(String slug) {
        log.debug("Incrementing view count for slug: {}", slug);

        projectRepository.incrementViewCountBySlug(slug);

        log.debug("View count incremented for slug: {}", slug);
    }

    @Override
    @Cacheable(key = "'top-viewed:' + #limit")
    public List<ProjectResponseDto> getTopViewedProjects(int limit) {
        log.debug("Fetching top {} viewed projects", limit);
        List<ProjectResponseDto> topViewed = projectRepository.findAllByOrderByViewCountDesc(PageRequest.of(0,limit))
                .stream()
                .map(projectMapper::toResponse)
                .toList();
        log.info("Retrieved {} top viewed projects", topViewed.size());
        return topViewed;
    }

    @Override
    @Cacheable(key = "'tag:' + #tag")
    public List<ProjectResponseDto> getProjectsByTag(String tag) {
        log.debug("Fetching projects by tag: {}", tag);
        List<ProjectResponseDto> byTag = projectRepository.findByTagName(tag).stream()
                .map(projectMapper::toResponse)
                .toList();
        log.info("Retrieved {} projects for tag '{}'", byTag.size(), tag);
        return byTag;
    }
}