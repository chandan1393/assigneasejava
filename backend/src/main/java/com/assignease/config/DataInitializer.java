package com.assignease.config;

import com.assignease.entity.User;
import com.assignease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@assignease.com")) {
            User admin = User.builder()
                .fullName("Super Admin")
                .email("admin@assignease.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(User.Role.ROLE_ADMIN)
                .enabled(true)
                .firstLogin(false)
                .build();
            userRepository.save(admin);
            log.info("✅ Default admin created: admin@assignease.com / Admin@123");
        }
    }
}
