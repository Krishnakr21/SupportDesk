package com.supportdesk.ticketsystem.config;

import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.model.enums.UserStatus;
import com.supportdesk.ticketsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Check if admin already exists
        if (!userRepository.existsByEmail("admin@example.com")) {

            User admin = new User();
            admin.setFullName("Super Admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("Admin123"));
            admin.setRole(Role.ADMIN);
            admin.setStatus(UserStatus.ACTIVE);

            userRepository.save(admin);

            System.out.println("⚡ DEFAULT ADMIN CREATED → admin@example.com / Admin123");
        } else {
            System.out.println("✔ Admin already exists. Skipping creation.");
        }
    }
}
