package com.supportdesk.ticketsystem.config;

import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.Category;
import com.supportdesk.ticketsystem.model.Priority;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.model.enums.UserStatus;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.repository.CategoryRepository;
import com.supportdesk.ticketsystem.repository.PriorityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PriorityRepository priorityRepository;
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

        // Seed Categories
        if (categoryRepository.count() == 0) {
            String[][] defaultCats = {
                {"Technical Support", "Hardware, Software, and Network troubleshooting"},
                {"Billing & Payments", "Subscription queries, invoicing, and billing errors"},
                {"Account & Security", "Password resets, permissions, and security alerts"},
                {"General Inquiry", "General questions and guidance"}
            };
            for (String[] catInfo : defaultCats) {
                Category cat = new Category();
                cat.setName(catInfo[0]);
                cat.setDescription(catInfo[1]);
                cat.setActive(true);
                cat.setDeleted(false);
                categoryRepository.save(cat);
            }
            System.out.println("⚡ DEFAULT CATEGORIES SEEDED");
        }

        // Seed Priorities
        if (priorityRepository.count() == 0) {
            Object[][] defaultPrios = {
                {"LOW", 72},
                {"MEDIUM", 48},
                {"HIGH", 24},
                {"URGENT", 4}
            };
            for (Object[] prioInfo : defaultPrios) {
                Priority prio = new Priority();
                prio.setName((String) prioInfo[0]);
                prio.setSlaHours((Integer) prioInfo[1]);
                prio.setActive(true);
                prio.setDeleted(false);
                priorityRepository.save(prio);
            }
            System.out.println("⚡ DEFAULT PRIORITIES SEEDED");
        }
    }
}
