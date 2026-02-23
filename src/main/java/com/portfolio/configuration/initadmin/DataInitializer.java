package com.portfolio.configuration.initadmin;


import com.portfolio.domain.entities.Profile;
import com.portfolio.domain.entities.Role;
import com.portfolio.domain.entities.User;
import com.portfolio.domain.enums.ERole;
import com.portfolio.repositories.RoleRepository;
import com.portfolio.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
// Create ADMIN role if it doesn't exist
        roleRepository.findByName(ERole.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(ERole.ROLE_ADMIN)
                                .description("Administrator role with full access")
                                .build()
                ));

// Create admin user if it doesn't exist
        if (userRepository.findByUsername("admin").isEmpty()) {
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));

            User admin = User.builder()
                    .username("admin")
                    .email("admin@gmail.com")
                    .password(passwordEncoder.encode("admin123")) // Initial password – change later
                    .enabled(true)
                    .accountNonLocked(true)
                    .roles(Set.of(adminRole))
                    .profile(new Profile()) // Initial empty profile
                    .build();
            userRepository.save(admin);
        }
    }
}