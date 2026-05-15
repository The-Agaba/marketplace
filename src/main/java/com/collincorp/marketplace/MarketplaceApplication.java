package com.collincorp.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import com.collincorp.marketplace.repository.UserRepository;
import com.collincorp.marketplace.entity.User;
import com.collincorp.marketplace.entity.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@SpringBootApplication
public class MarketplaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarketplaceApplication.class, args);
    }

    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Delete all other admins
            userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.ROLE_ADMIN && !"balozi@gmail.com".equals(u.getEmail()))
                    .forEach(u -> {
                        System.out.println("Deleting redundant admin: " + u.getEmail());
                        userRepository.delete(u);
                    });

            // 2. Ensure balozi exists as the ONLY admin
            User admin = userRepository.findByEmail("balozi@gmail.com").orElseGet(() -> {
                System.out.println("Creating primary admin: balozi@gmail.com");
                return User.builder()
                    .name("Balozi Admin")
                    .email("balozi@gmail.com")
                    .createdAt(LocalDateTime.now())
                    .build();
            });
            
            admin.setRole(Role.ROLE_ADMIN);
            admin.setPassword(passwordEncoder.encode("admin"));
            userRepository.save(admin);
            System.out.println("Primary admin synchronized.");
        };
    }
}
