package com.portfolio.domain.entities.project;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "projects")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;
    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(length = 1000)
    private String description;

    @Column(length = 400)
    private String imageUrl;
    @Builder.Default
    private Long viewCount = 0L;

    @Column(length = 450)
    private String projectUrl;

    @Column(length = 250)
    private String githubUrl;

    private Instant createdAt;
    private Instant updatedAt;

    @Builder.Default
    @Column(nullable = false)
    private Boolean featured = false;

    @ManyToMany
    @JoinTable(
            name = "project_tags",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @NotEmpty(message = "At least one tag is required")
    @Size(max = 10, message = "Maximum 10 tags allowed")
    private Set<Tag> tags = new HashSet<>();

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}