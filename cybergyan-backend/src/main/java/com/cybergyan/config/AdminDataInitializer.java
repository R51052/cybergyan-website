
package com.cybergyan.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.cybergyan.model.Admin;
import com.cybergyan.repository.AdminRepository;

@Configuration
public class AdminDataInitializer {

    @Value("${ADMIN_INITIAL_USERNAME:}")
    private String username;

    @Value("${ADMIN_INITIAL_EMAIL:}")
    private String email;

    @Value("${ADMIN_INITIAL_PASSWORD:}")
    private String initialPassword;

    @Bean
    public CommandLineRunner initializeAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Do not create another admin if one already exists.
            if (adminRepository.count() > 0) {
                System.out.println("Admin record already exists. Skipping initialization.");
                return;
            }

            if (username.isBlank() || email.isBlank()
                    || initialPassword.isBlank()) {
                throw new IllegalStateException(
                    "First admin is missing. Set ADMIN_INITIAL_USERNAME, "
                    + "ADMIN_INITIAL_EMAIL and ADMIN_INITIAL_PASSWORD."
                );
            }

            if (initialPassword.length() < 6) {
                throw new IllegalStateException(
                    "Initial admin password must contain at least 12 characters."
                );
            }

            Admin admin = new Admin();
            admin.setUsername(username.trim());
            admin.setEmail(email.trim());
            admin.setPassword(passwordEncoder.encode(initialPassword));
            admin.setRole("ADMIN");
            admin.setActive(true);

            adminRepository.save(admin);

            System.out.println("Initial admin created successfully.");
        };
    }
}
