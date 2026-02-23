package com.portfolio.repositories;


import com.portfolio.domain.entities.User;
import com.portfolio.domain.enums.ERole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Primary authentication lookups (used in UserDetailsService)
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    // Combined login lookup (username OR email)
    @Query("SELECT u FROM User u WHERE u.username = :identifier OR u.email = :identifier")
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);

    // Check duplicates before registration / update
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Find users with specific role (ManyToMany)
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") ERole roleName);

    // Find users that have ANY of the given roles
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name IN :roleNames")
    List<User> findByRolesIn(@Param("roleNames") Set<ERole> roleNames);

    // Find active users only (enabled = true)
    List<User> findByEnabledTrue();

    // Find users created after a date (for reports / activity tracking)
    List<User> findByCreatedAtAfter(Instant date);

    // Find users updated in last X days (for monitoring changes)
    @Query("SELECT u FROM User u WHERE u.updatedAt > :since")
    List<User> findRecentlyUpdated(@Param("since") Instant since);

    // Fetch user with roles eagerly (avoid N+1 when you need roles immediately)
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findWithRolesById(Long id);

    // Fetch user with profile and roles (full eager fetch when needed)
    @EntityGraph(attributePaths = {"profile", "roles"})
    Optional<User> findWithProfileAndRolesById(Long id);

    // Fetch user with profile and roles by username (common for profile page)
    @EntityGraph(attributePaths = {"profile", "roles"})
    Optional<User> findWithProfileAndRolesByUsername(String username);

    // Optional: lock account (if you implement lock feature)
    // @Modifying
    // @Query("UPDATE User u SET u.accountNonLocked = false WHERE u.id = :id")
    // void lockAccount(@Param("id") Long id);

    // Optional: disable user instead of delete
    // @Modifying
    // @Query("UPDATE User u SET u.enabled = false WHERE u.id = :id")
    // void disableUser(@Param("id") Long id);
}
