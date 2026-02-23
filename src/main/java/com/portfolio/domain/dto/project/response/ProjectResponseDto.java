package com.portfolio.domain.dto.project.response;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDto {
    private Long id;
    private String title;
    private String slug;
    private String description;
    private String imageUrl;
    private String projectUrl;
    private String githubUrl;
    private Long viewCount;

//    private Instant createdAt;
//    private Instant updatedAt;
//@JsonFormat(shape = JsonFormat.Shape.STRING)
private Instant createdAt;

  //  @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant updatedAt;
    private Set<String> tags;
    private boolean featured;
}
