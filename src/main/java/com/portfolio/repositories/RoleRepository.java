package com.portfolio.repositories;


import com.portfolio.domain.entities.Role;
import com.portfolio.domain.enums.ERole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Find role by enum name (most common lookup)
    Optional<Role> findByName(ERole name);

    // Check if a role with specific name exists (used in seeding / validation)
    boolean existsByName(ERole name);

    // Find role by name ignoring case (defensive)
    //<Role> findByNameIgnoreCase(String name);

    // Optional: if you want to list all roles with description containing keyword
    List<Role> findByDescriptionContainingIgnoreCase(String keyword);

    // Usually roles are few → no need for complex pagination here
}