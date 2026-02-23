package com.portfolio.repositories.project;


import com.portfolio.domain.entities.project.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ====================== Public Queries (Cacheable) ======================

    /** Find project by slug (unique identifier) */
    Optional<Project> findBySlug(String slug);

    /** Get all projects with tags eagerly loaded */
    @EntityGraph(attributePaths = {"tags"})
    List<Project> findAll();

    /** Get featured projects (pinned by admin) */
    @EntityGraph(attributePaths = {"tags"})
    List<Project> findByFeaturedTrueOrderByCreatedAtDesc();

    /** Get top viewed projects (sorted by view count) */
    @EntityGraph(attributePaths = {"tags"})
    List<Project> findAllByOrderByViewCountDesc(Pageable pageable);

    /** Search projects by title or description (case insensitive) */
    @Query("SELECT p FROM Project p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Project> searchProjects(@Param("keyword") String keyword);

    /** Get projects by tag name */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.tags t WHERE t.name = :tagName")
    List<Project> findByTagName(@Param("tagName") String tagName);

    /** Paginated projects */
    Page<Project> findAll(Pageable pageable);

    // ====================== Admin Operations ======================

    /** Increment view count (used in public detail page) */
    @Modifying
    @Query("UPDATE Project p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    void incrementViewCount(@Param("id") Long id);

    /** Check if project with this slug already exists */
    boolean existsBySlug(String slug);

    // ====================== Advanced Queries for Future ======================

    /** Get projects created in last N days */
    List<Project> findByCreatedAtAfter(java.time.Instant date);

    /** Get most recently updated projects */
    @EntityGraph(attributePaths = {"tags"})
    List<Project> findTop10ByOrderByUpdatedAtDesc();

    @Transactional
    @Modifying
    @Query("UPDATE Project p SET p.viewCount = p.viewCount + 1 WHERE p.slug = :slug")
    void incrementViewCountBySlug(@Param("slug") String slug);
}
