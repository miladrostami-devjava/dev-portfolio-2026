package com.portfolio.services;


import com.portfolio.domain.dto.auth.requests.LoginRequest;
import com.portfolio.domain.dto.auth.responses.JwtResponse;
import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.domain.entities.User;
import com.portfolio.domain.enums.ERole;

import java.util.Optional;
import java.util.Set;

public interface UserService {

    /**
     * Authenticates user and generates JWT (for login).
     * @param request the LoginRequest DTO
     * @return JwtResponse DTO
     */
    JwtResponse login(LoginRequest request);

    /**
     * Finds user by username (as entity, internal use).
     * @param username the username
     * @return optional User
     */
    Optional<User> findByUsername(String username);

    /**
     * Saves a new user (for future registration, with roles).
     * @param user the User entity (mapped from DTO internally)
     * @param roleNames set of ERole for assignment
     * @return saved User
     */
    User save(User user, Set<ERole> roleNames);

    /**
     * Gets user profile (delegates to ProfileService).
     * @param username the username
     * @return optional ProfileEditResponseDto
     */
    Optional<ProfileEditResponseDto> getUserProfile(String username);
}
