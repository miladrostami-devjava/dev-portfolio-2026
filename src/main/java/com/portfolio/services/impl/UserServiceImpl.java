package com.portfolio.services.impl;



import com.portfolio.configuration.security.JwtUtils;
import com.portfolio.domain.dto.auth.requests.LoginRequest;
import com.portfolio.domain.dto.auth.responses.JwtResponse;
import com.portfolio.domain.dto.profile.responses.ProfileEditResponseDto;
import com.portfolio.domain.entities.Profile;
import com.portfolio.domain.entities.Role;
import com.portfolio.domain.entities.User;
import com.portfolio.domain.enums.ERole;
import com.portfolio.domain.mapper.UserMapper;
import com.portfolio.exceptions.exception.DuplicateUserException;
import com.portfolio.exceptions.exception.InvalidCredentialsException;
import com.portfolio.repositories.UserRepository;
import com.portfolio.services.ProfileService;
import com.portfolio.services.RoleService;
import com.portfolio.services.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final ProfileService profileService;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public JwtResponse login(LoginRequest request) {
       try {
           // Business logic: authenticate
           log.info("Login attempt for identifier: {}", request.getUsernameOrEmail());
           Authentication authentication = authenticationManager.authenticate(
                   new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
           );
           SecurityContextHolder.getContext().setAuthentication(authentication);

           // Generate JWT
           String jwt = jwtUtils.generateJwtToken(authentication);

           // Find user and map to JwtResponse
           User user = findByUsername(request.getUsernameOrEmail())
                   .orElseThrow(() -> new InvalidCredentialsException("Invalid login credentials"));
           log.debug("User authenticated successfully: {}", user);
           return userMapper.toJwtResponse(user).toBuilder()
                   .accessToken(jwt)
                   .refreshToken(null) // If you don't have refresh, null
                   .expiresIn(jwtUtils.getExpirationTimeFromToken(jwt)) // Assumes method in JwtUtils
                   .build();
       } catch (Exception e) {
            log.error("Login failed for {} - reason: {}", request.getUsernameOrEmail(), e.getMessage(), e);
            throw e; // یا custom exception
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        log.debug("Attempting to find user by username: {}", username);

        Optional<User> user = userRepository.findByUsername(username);

        if (user.isPresent()) {
            log.debug("User found for username: {}", username);
        } else {
            log.debug("No user found for username: {}", username);
        }

        return user;
    }

    @Override
    @Transactional
    public User save(User user, Set<ERole> roleNames) {
        log.info("Starting user save operation for username: {}", user.getUsername());

        // Business logic: check duplicates
        if (userRepository.existsByUsername(user.getUsername()) || userRepository.existsByEmail(user.getEmail())) {
            log.warn("Duplicate check failed - username or email already exists: username={}, email={}",
                    user.getUsername(), user.getEmail());
            throw new DuplicateUserException("User already exists with username or email");
        }

        // Encode password
        log.debug("Encoding password for new user: {}", user.getUsername());
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Assign roles (using RoleService)
        log.debug("Assigning {} roles to user: {}", roleNames.size(), user.getUsername());
        Set<Role> roles = roleNames.stream()
                .map(roleName -> {
                    Optional<Role> roleOpt = roleService.findByName(roleName);
                    if (roleOpt.isEmpty()) {
                        log.warn("Role not found: {}", roleName);
                    }
                    return roleOpt;
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        user.setRoles(roles);
        log.debug("Assigned {} roles to user: {}", roles.size(), user.getUsername());

        // Save with profile if needed (default empty profile)
        if (user.getProfile() == null) {
            log.debug("No profile provided - creating default empty profile for user: {}", user.getUsername());
            user.setProfile(new Profile());
        }

        log.info("Saving user to database: username={}, email={}", user.getUsername(), user.getEmail());
        User savedUser = userRepository.save(user);

        log.info("User successfully saved with id: {}, username: {}", savedUser.getId(), savedUser.getUsername());

        return savedUser;
    }

    @Override
    public Optional<ProfileEditResponseDto> getUserProfile(String username) {
        log.debug("Request to get profile for username: {}", username);

        Optional<ProfileEditResponseDto> profile = profileService.getProfileByUsername(username);

        if (profile.isPresent()) {
            log.debug("Profile found for username: {}", username);
        } else {
            log.debug("No profile found for username: {}", username);
        }

        return profile;
    }

}
