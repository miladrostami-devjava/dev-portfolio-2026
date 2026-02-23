package com.portfolio.services;


import com.portfolio.domain.entities.Role;
import com.portfolio.domain.enums.ERole;

import java.util.Optional;
import java.util.Set;

public interface RoleService {

    /**
     * Finds role by enum name.
     * @param name the ERole enum
     * @return optional Role entity (mapped internally)
     */
    Optional<Role> findByName(ERole name);

    /**
     * Checks if role exists by name.
     * @param name the ERole enum
     * @return true if exists
     */
    boolean existsByName(ERole name);

    /**
     * Saves a new role (for seeding or admin).
     * @param role the Role to save
     * @return saved Role
     */
    Role save(Role role);

    /**
     * Gets all role names as set (for dropdowns or checks).
     * @return set of ERole names
     */
    Set<ERole> getAllRoleNames();
}