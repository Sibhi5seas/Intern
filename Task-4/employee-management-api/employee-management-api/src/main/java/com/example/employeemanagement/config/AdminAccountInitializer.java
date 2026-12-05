package com.example.employeemanagement.config;

import com.example.employeemanagement.entity.AppUser;
import com.example.employeemanagement.entity.Role;
import com.example.employeemanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {
    @Value("${app.admin.username:}")
    private String username;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Bean
    CommandLineRunner createInitialAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (username.isBlank() && email.isBlank() && password.isBlank()) {
                return;
            }
            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                throw new IllegalStateException("Set ADMIN_USERNAME, ADMIN_EMAIL and ADMIN_PASSWORD together.");
            }
            if (password.length() < 12) {
                throw new IllegalStateException("Initial ADMIN_PASSWORD must contain at least 12 characters.");
            }
            if (userRepository.existsByUsername(username)) {
                return;
            }
            if (userRepository.existsByEmailIgnoreCase(email)) {
                throw new IllegalStateException("The configured ADMIN_EMAIL is already used by another account.");
            }
            userRepository.save(new AppUser(username, email.toLowerCase(),
                    passwordEncoder.encode(password), Role.ADMIN));
        };
    }
}
