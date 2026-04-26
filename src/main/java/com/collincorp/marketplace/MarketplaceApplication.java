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
            User admin = userRepository.findByEmail("balozi@gmail.com").orElseGet(() -> 
                User.builder()
                    .name("balozi")
                    .email("balozi@gmail.com")
                    .role(Role.ROLE_ADMIN)
                    .createdAt(LocalDateTime.now())
                    .build()
            );
            admin.setPassword(passwordEncoder.encode("admin"));
            userRepository.save(admin);
        };
    }
}
