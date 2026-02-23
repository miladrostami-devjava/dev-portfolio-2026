package com.portfolio.domain.mapper.project;


import com.portfolio.domain.dto.project.request.ProjectRequestDto;
import com.portfolio.domain.dto.project.response.ProjectResponseDto;
import com.portfolio.domain.entities.project.Project;
import com.portfolio.domain.entities.project.Tag;
import org.mapstruct.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProjectMapper {

    // ===================== Response Mapping =====================
    /*@Mapping(target = "tags", source = "tags")
    ProjectResponseDto toResponse(Project project);*/

    @Mapping(target = "tags", expression = "java(mapTagsToStrings(project.getTags()))")
    ProjectResponseDto toResponse(Project project);


    // ===================== Request to Entity =====================
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Project toEntity(ProjectRequestDto dto);

    // ===================== Update Entity =====================

    @Mapping(target = "tags",ignore = true)
    @Mapping(target = "slug", ignore = true)

    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateProjectFromDto(ProjectRequestDto dto, @MappingTarget Project project);

    // ===================== Helper Methods =====================

    // Map Project.tags (Set<Tag>) → Set<String>
    default Set<String> mapTagsToStrings(Set<Tag> tags) {
        if (tags == null) return new HashSet<>();
        return tags.stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());
    }

    // Map Set<String> → Set<Tag>
    default Set<Tag> mapStringsToTags(Set<String> tagNames) {
        if (tagNames == null) return new HashSet<>();
        return tagNames.stream()
                .map(name -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tag;
                }).collect(Collectors.toSet());
    }

    // Tell MapStruct explicitly to use helpers
    @Mapping(target = "tags", expression = "java(mapTagsToStrings(project.getTags()))")
    ProjectResponseDto projectToResponse(Project project);

    @Mapping(target = "tags", expression = "java(mapStringsToTags(dto.getTags()))")
    Project projectRequestDtoToEntity(ProjectRequestDto dto);
}