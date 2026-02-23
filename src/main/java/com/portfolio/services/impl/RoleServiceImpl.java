package com.portfolio.services.impl;


import com.portfolio.domain.entities.Role;
import com.portfolio.domain.enums.ERole;
import com.portfolio.exceptions.exception.DuplicateUserException;
import com.portfolio.repositories.RoleRepository;
import com.portfolio.services.RoleService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    private static final Logger log = LoggerFactory.getLogger(RoleServiceImpl.class);


    @Override
    public Optional<Role> findByName(ERole name) {
        log.debug("Searching for role by name: {}", name);

        Optional<Role> role = roleRepository.findByName(name);

        if (role.isPresent()) {
            log.debug("Role found: {}", name);
        } else {
            log.debug("No role found for name: {}", name);
        }

        return role;
    }

    @Override
    public boolean existsByName(ERole name) {
        log.trace("Checking existence of role: {}", name);

        boolean exists = roleRepository.existsByName(name);

        log.trace("Role existence check result for {}: {}", name, exists);

        return exists;
    }

    @Override
    @Transactional
    public Role save(Role role) {
        log.info("Attempting to save new role: {}", role.getName());

        if (existsByName(role.getName())) {
            log.warn("Duplicate role detected during save: {}", role.getName());
            throw new DuplicateUserException("Role already exists: " + role.getName());
        }

        log.debug("No duplicate found - proceeding to save role: {}", role.getName());

        Role savedRole = roleRepository.save(role);

        log.info("Role successfully saved: id={}, name={}", savedRole.getId(), savedRole.getName());

        return savedRole;
    }

    @Override
    public Set<ERole> getAllRoleNames() {
        log.debug("Fetching all role names");

        Set<ERole> roleNames = roleRepository.findAll().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        log.debug("Retrieved {} role names", roleNames.size());

        return roleNames;
    }
}
